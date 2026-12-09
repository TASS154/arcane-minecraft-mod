package com.arcane.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Geometria dos pescocos da Hidra, compartilhada pelo servidor (origem das magias, mordidas e distribuicao dos alvos)
 * e pelo renderer (que monta o modelo com os mesmos numeros). Assim a origem de cada cabeca e UMA so: o ponto de
 * nascimento do pescoco no ombro, nao o centro do corpo.
 *
 * <p>Convencao do modelo (px): -Z e a frente, y negativo e para cima, x negativo e o lado DIREITO do bicho (como nos
 * modelos de vanilla). O renderer de vanilla aplica, nesta ordem: translate(0,-1.501,0), scale(s), scale(-1,-1,1) e
 * giro de (180 - yBodyRot) em Y; {@link #toWorld} repete essa conta.
 */
public final class HydraNeck {
  public static final int NECKS = 9, SEG = 13;
  /** Ponto de nascimento base (px): ombro, 16 acima da origem do modelo e 28 a frente. */
  public static final float ROOT_Y = -16f, ROOT_Z = -28f, ROW_DY = 3f, ROW_DZ = 3f;
  /** Folga do crânio ate a ponta do focinho, a partir do pivo do ultimo gomo (px). */
  private static final float HEAD_PX = 4.2f + 12f;

  private HydraNeck() {}

  /** Posicao no leque, de -1 (primeira cabeca) a 1 (ultima). */
  public static float spread(int i, int n) { return n <= 1 ? 0f : (i / (float) (n - 1)) * 2f - 1f; }

  /** Com mais de 4 pescocos, os de indice impar nascem numa segunda fileira (mais alta e mais atras). */
  public static float row(int i, int n) { return n > 4 ? (i % 2) : 0f; }

  public static float rootX(int i, int n) { return spread(i, n) * (n > 4 ? 11.5f : 9f); }

  public static float rootY(int i, int n) { return ROOT_Y - row(i, n) * ROW_DY; }

  public static float rootZ(int i, int n) { return ROOT_Z + row(i, n) * ROW_DZ; }

  /** Comprimento do gomo k (px); os gomos afinam para a cabeca. */
  public static float segLen(int k) { return 6.4f - k * 0.15f; }

  /** Largura do gomo k (px). */
  public static float segWidth(int k) { return Math.max(3.4f, 7f - 0.25f * k); }

  /** Deslocamento do pivo do gomo k (k >= 1) em relacao ao pivo do gomo anterior (px, ao longo de -Z). */
  public static float segStep(int k) { return -segLen(k - 1) + 0.5f; }

  /** Comprimento do pescoco esticado, do ponto de nascimento ao focinho (px do modelo). */
  public static float lengthPx() {
    float sum = HEAD_PX;
    for (int k = 1; k < SEG; k++) sum += -segStep(k);
    return sum;
  }

  /** Comprimento do pescoco esticado em blocos, na escala da Hidra. */
  public static double lengthBlocks(double scale) { return lengthPx() / 16.0 * scale; }

  /** Ponto do modelo (px) para o mundo, relativo a posicao da entidade, para a escala e a guinada do corpo dados. */
  public static Vec3 toWorld(double xp, double yp, double zp, float yBodyRot, double scale) {
    double cx = xp / 16.0 * scale, cy = (yp / 16.0 - 1.501) * scale, cz = zp / 16.0 * scale;
    double dx = -cx, dy = -cy, dz = cz; // scale(-1, -1, 1)
    double th = Math.toRadians(180.0 - yBodyRot);
    double cos = Math.cos(th), sin = Math.sin(th);
    return new Vec3(cos * dx + sin * dz, dy, -sin * dx + cos * dz);
  }

  /** Ponto de nascimento da cabeca i (de n), relativo a posicao da entidade. */
  public static Vec3 rootOffset(int i, int n, float yBodyRot, double scale) {
    return toWorld(rootX(i, n), rootY(i, n), rootZ(i, n), yBodyRot, scale);
  }

  /** Lado da cabeca i: negativo = direita do bicho, positivo = esquerda (so o sinal e a ordem importam). */
  public static double sideOf(Vec3 offsetFromBody, float yBodyRot) {
    double yaw = Math.toRadians(yBodyRot);
    // esquerda do bicho em coordenadas do mundo: (cos yaw, sin yaw) (a direita e o oposto)
    return offsetFromBody.x * Math.cos(yaw) + offsetFromBody.z * Math.sin(yaw);
  }

  /** Distancia entre duas caixas (0 se elas se tocam ou se sobrepoem): a hitbox real, nao o centro. */
  public static double boxGap(AABB a, AABB b) {
    double dx = Math.max(0, Math.max(a.minX - b.maxX, b.minX - a.maxX));
    double dy = Math.max(0, Math.max(a.minY - b.maxY, b.minY - a.maxY));
    double dz = Math.max(0, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  }

  /** Distancia de um ponto a uma caixa (0 dentro dela). */
  public static double distanceToBox(Vec3 p, AABB box) {
    double dx = Math.max(0, Math.max(box.minX - p.x, p.x - box.maxX));
    double dy = Math.max(0, Math.max(box.minY - p.y, p.y - box.maxY));
    double dz = Math.max(0, Math.max(box.minZ - p.z, p.z - box.maxZ));
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  }

  /**
   * Casa cabecas e alvos pelo lado: a cabeca mais a esquerda pega o alvo mais a esquerda (o que evita cruzar os pescocos
   * e uma cabeca esquerda mirar um alvo que esta a direita). {@code headSide[h]} e {@code planSide[p]} crescem para a
   * ESQUERDA do bicho; o plano tem um item por cabeca (alvos repetidos quando varias cabecas dividem a mesma presa).
   * Devolve, para cada cabeca, o indice do item do plano ou -1 (sobra de cabecas).
   */
  public static int[] matchBySide(double[] headSide, double[] planSide) {
    int heads = headSide.length;
    int[] out = new int[heads];
    java.util.Arrays.fill(out, -1);
    Integer[] hOrder = new Integer[heads];
    for (int h = 0; h < heads; h++) hOrder[h] = h;
    java.util.Arrays.sort(hOrder, java.util.Comparator.comparingDouble(h -> headSide[h]));
    Integer[] pOrder = new Integer[planSide.length];
    for (int p = 0; p < pOrder.length; p++) pOrder[p] = p;
    java.util.Arrays.sort(pOrder, java.util.Comparator.comparingDouble(p -> planSide[p]));
    for (int k = 0; k < Math.min(heads, pOrder.length); k++) out[hOrder[k]] = pOrder[k];
    return out;
  }
}
