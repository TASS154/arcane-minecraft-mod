package com.arcane.client.render;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Varredura das arestas do pulso: faces viram arestas, as repetidas se fundem, o que esta aceso e uma janela do vetor
 * ordenado e o orcamento por quadro e respeitado. Usa um "mundo" falso (grade de solidos) e a mesma regra de selecao do
 * servidor (celula de ar com vizinho solido), sem nada do jogo.
 */
class EdgeSweepTest {
  private static final int DOWN = 1, UP = 1 << 1, NORTH = 1 << 2, SOUTH = 1 << 3, WEST = 1 << 4, EAST = 1 << 5;

  private static byte[] point(int dx, int dy, int dz, int faces) {
    return new byte[] {(byte) dx, (byte) dy, (byte) dz, (byte) faces};
  }

  private static byte[] concat(byte[]... parts) {
    int n = 0;
    for (byte[] p : parts) n += p.length;
    byte[] out = new byte[n];
    int at = 0;
    for (byte[] p : parts) {
      System.arraycopy(p, 0, out, at, p.length);
      at += p.length;
    }
    return out;
  }

  /** Mesma regra do Eco no servidor, mas varrendo a grade em ordem: celula de ar que toca solido, com a mascara das faces. */
  private static byte[] scan(boolean[][][] solid, int ox, int oy, int oz, int max) {
    int[][] dirs = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    List<byte[]> out = new ArrayList<>();
    for (int x = 0; x < solid.length && out.size() < max; x++) {
      for (int y = 0; y < solid[x].length && out.size() < max; y++) {
        for (int z = 0; z < solid[x][y].length && out.size() < max; z++) {
          if (solid[x][y][z]) continue;
          int faces = 0;
          for (int f = 0; f < 6; f++) {
            int nx = x + dirs[f][0], ny = y + dirs[f][1], nz = z + dirs[f][2];
            boolean inside = nx >= 0 && ny >= 0 && nz >= 0 && nx < solid.length && ny < solid[x].length && nz < solid[x][y].length;
            if (inside && solid[nx][ny][nz]) faces |= 1 << f;
          }
          if (faces != 0) out.add(point(x - ox, y - oy, z - oz, faces));
        }
      }
    }
    return concat(out.toArray(new byte[0][]));
  }

  /** Corredor: secao de 5x5 com o miolo de 3x3 vazio, e este comprimento em x. */
  private static boolean[][][] corridor(int length) {
    boolean[][][] solid = new boolean[length][5][5];
    for (int x = 0; x < length; x++) {
      for (int y = 0; y < 5; y++) for (int z = 0; z < 5; z++) solid[x][y][z] = y == 0 || y == 4 || z == 0 || z == 4;
    }
    return solid;
  }

  @Test
  void aLoneFaceBecomesFourEdgesAndTheWholeCubeTwelve() {
    var one = EdgeSweep.build(point(0, 0, 0, DOWN), 1, 0.5, 0.5, 0.5, 20f);
    assertEquals(4, one.size(), "uma face, quatro arestas");
    var cube = EdgeSweep.build(point(0, 0, 0, DOWN | UP | NORTH | SOUTH | WEST | EAST), 1, 0.5, 0.5, 0.5, 20f);
    assertEquals(12, cube.size(), "seis faces dividem as arestas do cubo: 12");
    var corner = EdgeSweep.build(point(0, 0, 0, DOWN | NORTH), 1, 0.5, 0.5, 0.5, 20f);
    assertEquals(7, corner.size(), "duas faces em L dividem uma aresta (o canto)");
  }

  @Test
  void edgesSharedBetweenNeighbourCellsMergeAndLightWithTheFirstOne() {
    // duas celulas lado a lado no chao: 4 + 4 - 1 aresta em comum
    var data = concat(point(0, 0, 0, DOWN), point(1, 0, 0, DOWN));
    var set = EdgeSweep.build(data, 2, 0.5, 5.0, 0.5, 20f);
    assertEquals(7, set.size());
    var again = EdgeSweep.build(data, 2, 0.5, 5.0, 0.5, 20f);
    assertArrayEquals(set.a(), again.a(), "deterministico");
    assertArrayEquals(set.b(), again.b());
    assertArrayEquals(set.pass(), again.pass());
    float nearPass = PulseMath.passTick((float) Math.sqrt(0 + 4.5 * 4.5 + 0), 20f);
    assertEquals(nearPass, set.pass()[0], 1e-4f, "a primeira arestas a acender e a da celula mais perto");
  }

  @Test
  void edgesComeSortedByTheTickTheFrontPassesThem() {
    var data = concat(point(10, 0, 0, DOWN), point(2, 0, 0, DOWN), point(-6, 1, 3, UP), point(0, 0, 0, NORTH));
    var set = EdgeSweep.build(data, 4, 0.5, 0.5, 0.5, 20f);
    assertTrue(set.size() > 0);
    for (int i = 1; i < set.size(); i++) assertTrue(set.pass()[i] >= set.pass()[i - 1], "ordenado em " + i);
    for (float pass : set.pass()) assertTrue(pass >= 0f && pass <= PulseMath.GROW_TICKS + 1e-4, "dentro do crescimento do anel");
  }

  @Test
  void packedCornersRoundTripAndStayInside21Bits() {
    for (int x : new int[] {-41, -1, 0, 1, 33, 41}) {
      for (int y : new int[] {-41, 0, 41}) {
        int p = EdgeSweep.pack(x, y, -x);
        assertEquals(x, EdgeSweep.unpackX(p));
        assertEquals(y, EdgeSweep.unpackY(p));
        assertEquals(-x, EdgeSweep.unpackZ(p));
        assertTrue(p >= 0 && p < (1 << 21));
      }
    }
  }

  @Test
  void pointsWithoutFacesOrFarOutsideAreIgnoredAndTheCountIsHonoured() {
    var data = concat(point(0, 0, 0, 0), point(100, 0, 0, DOWN), point(0, -90, 0, UP), point(1, 1, 1, DOWN), point(2, 2, 2, DOWN));
    assertEquals(0, EdgeSweep.build(data, 3, 0.5, 0.5, 0.5, 20f).size(), "sem face e longe demais nao contam");
    assertEquals(4, EdgeSweep.build(data, 4, 0.5, 0.5, 0.5, 20f).size(), "so o quarto ponto vale");
    assertEquals(4, EdgeSweep.build(data, 4000, 0.5, 0.5, 0.5, 20f).size() / 2, "a contagem maior que os dados e cortada nos dados (2 pontos validos, 8 arestas)");
    assertEquals(0, EdgeSweep.build(data, -5, 0.5, 0.5, 0.5, 20f).size());
    assertSame(EdgeSweep.EdgeSet.EMPTY, EdgeSweep.build(new byte[0], 0, 0, 0, 0, 20f));
    assertEquals(0, EdgeSweep.window(EdgeSweep.EdgeSet.EMPTY, 10f, 100)[1]);
  }

  @Test
  void nothingIsLitBeforeTheFrontPassesAndEverythingFadesAfterTheLinger() {
    var data = concat(point(8, 0, 0, DOWN), point(15, 0, 0, DOWN));
    var set = EdgeSweep.build(data, 2, 0.5, 0.5, 0.5, 20f);
    int[] none = EdgeSweep.window(set, 0f, 1500);
    assertEquals(0, none[1] - none[0], "no tick 0 o anel ainda esta na origem");
    float firstPass = set.pass()[0], lastPass = set.pass()[set.size() - 1];
    int[] early = EdgeSweep.window(set, firstPass + 0.01f, 1500);
    assertTrue(early[1] - early[0] > 0 && early[1] - early[0] < set.size(), "so as que o anel ja passou");
    int[] all = EdgeSweep.window(set, lastPass + 0.01f, 1500);
    assertEquals(set.size(), all[1] - all[0], "depois de passar por todas, todas acesas");
    int[] gone = EdgeSweep.window(set, lastPass + PulseMath.EDGE_LINGER_TICKS + 1f, 1500);
    assertEquals(0, gone[1] - gone[0], "depois do apagar, nada");
    int[] half = EdgeSweep.window(set, firstPass + PulseMath.EDGE_LINGER_TICKS + 0.01f, 1500);
    assertTrue(half[0] > 0, "as primeiras ja apagaram e saem da janela");
  }

  @Test
  void theFrameBudgetIsRespectedAndKeepsTheNewestEdges() {
    var set = EdgeSweep.build(concat(point(1, 0, 0, DOWN), point(5, 0, 0, DOWN), point(9, 0, 0, DOWN), point(14, 0, 0, DOWN)), 4, 0.5, 0.5, 0.5, 20f);
    assertEquals(16, set.size());
    float at = set.pass()[set.size() - 1] + 0.01f;
    int[] full = EdgeSweep.window(set, at, 1500);
    assertEquals(16, full[1] - full[0]);
    int[] cut = EdgeSweep.window(set, at, 5);
    assertEquals(5, cut[1] - cut[0], "so 5 arestas no quadro");
    assertEquals(full[1], cut[1], "ficam as ultimas, as que a frente passou por ultimo");
    assertEquals(0, EdgeSweep.window(set, at, 0)[1] - EdgeSweep.window(set, at, 0)[0], "orcamento zero, nada");
    assertEquals(0, EdgeSweep.window(set, at, -3)[1] - EdgeSweep.window(set, at, -3)[0], "orcamento negativo, nada");
  }

  @Test
  void aFakeCaveWithMoreEdgesThanTheBudgetNeverDrawsMoreThanTheBudgetInAnyFrame() {
    // rocha cheia de bolsoes de ar isolados (um a cada 2 blocos): cada ponto tem as 6 faces e 12 arestas proprias
    boolean[][][] solid = new boolean[24][24][24];
    for (int x = 0; x < 24; x++) for (int y = 0; y < 24; y++) for (int z = 0; z < 24; z++) solid[x][y][z] = !(x % 2 == 1 && y % 2 == 1 && z % 2 == 1);
    byte[] points = scan(solid, 12, 12, 12, 700);
    assertEquals(700, points.length / EdgeSweep.BYTES_PER_POINT, "o mundo falso enche os 700 pontos do Eco");
    var set = EdgeSweep.build(points, 700, 0.5, 0.5, 0.5, 20f);
    assertTrue(set.size() > PulseMath.EDGE_BUDGET, "a caverna tem mais arestas que o orcamento: " + set.size());
    int budget = PulseMath.EDGE_BUDGET;
    int peak = 0;
    for (float age = 0f; age <= PulseMath.lifeTicks(); age += 0.25f) {
      int[] w = EdgeSweep.window(set, age, budget);
      int n = w[1] - w[0];
      assertTrue(n >= 0 && n <= budget, "quadro " + age + " com " + n + " arestas");
      assertTrue(w[0] >= 0 && w[1] <= set.size());
      peak = Math.max(peak, n);
      for (int i = w[0]; i < w[1]; i++) assertTrue(set.pass()[i] <= age, "so o que a frente ja passou");
    }
    assertEquals(budget, peak, "em algum quadro o orcamento inteiro e usado");
    int reduced = PulseMath.edgeBudget(0.25);
    for (float age = 0f; age <= PulseMath.lifeTicks(); age += 1f) {
      int[] w = EdgeSweep.window(set, age, reduced);
      assertTrue(w[1] - w[0] <= reduced, "qualidade baixa, orcamento menor");
    }
  }

  @Test
  void edgesOnlyTouchRevealedWallFaces() {
    boolean[][][] solid = corridor(6);
    byte[] points = scan(solid, 0, 2, 2, 700);
    var set = EdgeSweep.build(points, points.length / EdgeSweep.BYTES_PER_POINT, 0.5, 0.5, 0.5, 20f);
    // toda aresta tem comprimento 1 e fica ao longo de um eixo
    for (int i = 0; i < set.size(); i++) {
      int dx = Math.abs(EdgeSweep.unpackX(set.a()[i]) - EdgeSweep.unpackX(set.b()[i]));
      int dy = Math.abs(EdgeSweep.unpackY(set.a()[i]) - EdgeSweep.unpackY(set.b()[i]));
      int dz = Math.abs(EdgeSweep.unpackZ(set.a()[i]) - EdgeSweep.unpackZ(set.b()[i]));
      assertEquals(1, dx + dy + dz, "aresta unitaria no eixo: " + dx + "," + dy + "," + dz);
    }
  }
}
