package com.arcane.entity;

import java.util.UUID;

/**
 * Aparencia da Hidra: qual modelo e qual paleta ela usa. A escolha e determinista, vinda da SEMENTE da entidade (o
 * UUID, que nao muda) e do GLIFO que ela guarda (0..6, ou -1 sem glifo): a mesma Hidra parece sempre igual, e duas
 * Hidras do mesmo glifo podem diferir.
 *
 * <p>Ponto de extensao: {@link #MODEL_COUNT} e {@link #GLYPH_MODEL}. Hoje existe so o modelo procedural (indice 0).
 * Quando os exports de {@code tools/blockbench/models/export} (hydra_tempo, hydra_colapso...) forem convertidos para
 * camadas de modelo, basta registrar a camada nova em {@code HydraRenderer.LAYERS}, aumentar {@link #MODEL_COUNT} e,
 * se o modelo for exclusivo de um glifo, apontar o glifo em {@link #GLYPH_MODEL}. Os modelos genericos (sem glifo
 * exclusivo) sao sorteados pela semente.
 */
public final class HydraLooks {
  private HydraLooks() {}

  /** Quantos modelos existem (indice 0 = procedural atual). */
  public static final int MODEL_COUNT = 1;

  /** Modelo exclusivo de cada glifo (0..6, ordem de HydraLairs.ORIGINALS); 0 = usa o sorteio por semente. */
  static final int[] GLYPH_MODEL = {0, 0, 0, 0, 0, 0, 0};

  /** Paletas (multiplicadores RGB sobre o tom do estagio e do glifo): couro neutro, gelido, quente, musgo, ametista, ferrugem. */
  public static final float[][] PALETTES = {
      {1.00f, 1.00f, 1.00f}, {0.85f, 1.00f, 1.15f}, {1.12f, 0.92f, 0.80f},
      {0.92f, 1.12f, 0.88f}, {1.10f, 0.88f, 1.10f}, {0.90f, 0.95f, 0.80f}};

  public static long seedOf(UUID id) { return id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 21); }

  private static long mix(long seed, int glyph, long salt) {
    long z = seed + (glyph + 2L) * 0x9E3779B97F4A7C15L + salt * 0xBF58476D1CE4E5B9L;
    z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
    z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
    return z ^ (z >>> 31);
  }

  /** Modelo da Hidra: o exclusivo do glifo, se houver; senao um dos modelos genericos, pela semente. */
  public static int modelIndex(long seed, int glyph) {
    if (glyph >= 0 && glyph < GLYPH_MODEL.length && GLYPH_MODEL[glyph] > 0 && GLYPH_MODEL[glyph] < MODEL_COUNT) return GLYPH_MODEL[glyph];
    return (int) Math.floorMod(mix(seed, 0, 1), (long) MODEL_COUNT);
  }

  /** Paleta da Hidra: depende da semente e do glifo (o glifo desloca o sorteio). */
  public static int paletteIndex(long seed, int glyph) {
    return (int) Math.floorMod(mix(seed, glyph, 2), (long) PALETTES.length);
  }

  public static float[] palette(long seed, int glyph) { return PALETTES[paletteIndex(seed, glyph)]; }
}
