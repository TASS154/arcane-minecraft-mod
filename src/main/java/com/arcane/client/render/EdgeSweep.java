package com.arcane.client.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Varredura pura das arestas reveladas pelo Eco (sem nada do jogo ou do cliente, para testar em JUnit com um "mundo"
 * falso). O servidor manda os pontos revelados: celulas de ar com a mascara das faces que tocam parede. Aqui cada face vira
 * 4 arestas, as arestas repetidas entre celulas vizinhas se fundem, e cada uma ganha o tick em que a frente do anel passa
 * por ela ({@link PulseMath#passTick}). O resultado fica ordenado por esse tick, entao o que esta aceso num instante e uma
 * janela continua do vetor ({@link #window}), e o orcamento por quadro e so pegar as ultimas (as mais novas e mais brilhantes).
 *
 * <p>Formato dos pontos: {@link #BYTES_PER_POINT} bytes cada: dx, dy, dz (assinados, relativos ao bloco base) e a mascara
 * de faces (bit i = a celula vizinha na direcao {@code Direction.get3DDataValue() == i} e solida: 0 baixo, 1 cima, 2 norte,
 * 3 sul, 4 oeste, 5 leste).
 */
public final class EdgeSweep {
  private EdgeSweep() {}

  public static final int BYTES_PER_POINT = 4;
  /** Celulas alem disto do bloco base sao descartadas (o raio maximo do Eco e 32). */
  public static final int MAX_OFFSET = 40;
  /** Deslocamento que deixa cada canto do pack entre 0 e 127. */
  private static final int BIAS = 64;

  /** Arestas fundidas, ordenadas por {@code pass}; os cantos estao empacotados ({@link #pack}) relativos ao bloco base. */
  public record EdgeSet(int[] a, int[] b, float[] pass) {
    public static final EdgeSet EMPTY = new EdgeSet(new int[0], new int[0], new float[0]);

    public int size() { return pass.length; }
  }

  /** Quatro cantos (offsets 0 ou 1) de cada face, na ordem de {@code Direction.get3DDataValue()}: em volta, para formar o laco. */
  private static final int[][][] FACE_CORNERS = {
      {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}}, // baixo
      {{0, 1, 0}, {1, 1, 0}, {1, 1, 1}, {0, 1, 1}}, // cima
      {{0, 0, 0}, {1, 0, 0}, {1, 1, 0}, {0, 1, 0}}, // norte (z)
      {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}}, // sul (z + 1)
      {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}}, // oeste (x)
      {{1, 0, 0}, {1, 0, 1}, {1, 1, 1}, {1, 1, 0}}, // leste (x + 1)
  };

  /** Empacota um canto (coordenadas inteiras relativas ao bloco base, de -64 a 63) em 21 bits. */
  public static int pack(int x, int y, int z) {
    return (x + BIAS) | ((y + BIAS) << 7) | ((z + BIAS) << 14);
  }

  public static int unpackX(int p) { return (p & 127) - BIAS; }

  public static int unpackY(int p) { return ((p >> 7) & 127) - BIAS; }

  public static int unpackZ(int p) { return ((p >> 14) & 127) - BIAS; }

  /**
   * Monta as arestas de {@code count} pontos. {@code (ox, oy, oz)} e a origem do pulso relativa ao canto do bloco base (a
   * distancia ao anel sai do centro de cada celula). Pontos fora de {@link #MAX_OFFSET} ou sem face sao ignorados. Uma aresta
   * compartilhada acende quando a primeira das celulas que a tocam for atingida.
   */
  public static EdgeSet build(byte[] points, int count, double ox, double oy, double oz, float finalRadius) {
    int n = Math.min(Math.max(0, count), points.length / BYTES_PER_POINT);
    Map<Long, Float> merged = new HashMap<>();
    for (int i = 0; i < n; i++) {
      int dx = points[i * BYTES_PER_POINT], dy = points[i * BYTES_PER_POINT + 1], dz = points[i * BYTES_PER_POINT + 2];
      int faces = points[i * BYTES_PER_POINT + 3] & 63;
      if (faces == 0 || Math.abs(dx) > MAX_OFFSET || Math.abs(dy) > MAX_OFFSET || Math.abs(dz) > MAX_OFFSET) continue;
      float dist = (float) Math.sqrt(sq(dx + 0.5 - ox) + sq(dy + 0.5 - oy) + sq(dz + 0.5 - oz));
      float pass = PulseMath.passTick(dist, finalRadius);
      for (int f = 0; f < 6; f++) {
        if ((faces & (1 << f)) == 0) continue;
        int[][] c = FACE_CORNERS[f];
        for (int k = 0; k < 4; k++) {
          int[] p = c[k], q = c[(k + 1) & 3];
          int pa = pack(dx + p[0], dy + p[1], dz + p[2]), pb = pack(dx + q[0], dy + q[1], dz + q[2]);
          long key = pa < pb ? ((long) pa << 21) | pb : ((long) pb << 21) | pa;
          merged.merge(key, pass, Math::min);
        }
      }
    }
    if (merged.isEmpty()) return EdgeSet.EMPTY;
    List<Map.Entry<Long, Float>> sorted = new ArrayList<>(merged.entrySet());
    sorted.sort((l, r) -> {
      int c = Float.compare(l.getValue(), r.getValue());
      return c != 0 ? c : Long.compare(l.getKey(), r.getKey()); // desempate fixo: mesma entrada, mesmo resultado
    });
    int[] a = new int[sorted.size()], b = new int[sorted.size()];
    float[] pass = new float[sorted.size()];
    for (int i = 0; i < a.length; i++) {
      long key = sorted.get(i).getKey();
      a[i] = (int) (key >> 21);
      b[i] = (int) (key & ((1 << 21) - 1));
      pass[i] = sorted.get(i).getValue();
    }
    return new EdgeSet(a, b, pass);
  }

  /**
   * Janela {@code [from, to)} das arestas acesas no tick {@code age} e dentro do orcamento: as que a frente ja passou e que
   * ainda nao apagaram de todo; se forem mais que {@code budget}, ficam as ultimas (as que a frente passou mais recentemente).
   */
  public static int[] window(EdgeSet set, float age, int budget) {
    int to = firstIndexAfter(set.pass(), age);
    int from = firstIndexAfter(set.pass(), age - PulseMath.EDGE_LINGER_TICKS);
    if (to - from > budget) from = to - Math.max(0, budget);
    return new int[] {Math.min(from, to), to};
  }

  /** Primeiro indice com {@code pass > t} (busca binaria; o vetor esta ordenado). */
  static int firstIndexAfter(float[] pass, float t) {
    int idx = Arrays.binarySearch(pass, t);
    if (idx >= 0) {
      while (idx < pass.length && pass[idx] <= t) idx++;
      return idx;
    }
    return -idx - 1;
  }

  private static double sq(double v) { return v * v; }
}
