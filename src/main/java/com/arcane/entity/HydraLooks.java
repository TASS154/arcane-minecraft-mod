package com.arcane.entity;

import java.util.UUID;

/**
 * Aparencia da Hidra: qual modelo e qual paleta ela usa. A escolha e determinista, vinda da SEMENTE da entidade (o
 * UUID, que nao muda) e do GLIFO que ela guarda (0..6, ou -1 sem glifo): a mesma Hidra parece sempre igual, e duas
 * Hidras do mesmo glifo podem diferir.
 *
 * <p>Ponto de extensao: {@link #GLYPH_MODELS}. Cada glifo tem o seu modelo do Blockbench (mais variantes sorteadas pela
 * semente); sem glifo vale o modelo procedural. Para um modelo novo, importe-o com {@code tools/import_blockbench.py} e
 * liste o nome aqui. A paleta (multiplicador de cor) tambem sai da semente e do glifo.
 */
public final class HydraLooks {
  private HydraLooks() {}

  /**
   * Modelos do Blockbench de cada glifo (0..6, a ordem de {@code HydraLairs.ORIGINALS}: time_stop, rewind, space_collapse,
   * annihilate, eclipse, genesis, gravity_inversion): o primeiro e o modelo base do glifo, os seguintes sao variantes
   * (exemplos de traços sorteados). Quem nao tem glifo (variante -1) usa o modelo procedural. Os arquivos estao em
   * {@code assets/arcane/geo} (ver {@code tools/import_blockbench.py}).
   */
  public static final String[][] GLYPH_MODELS = {
      {"hydra_tempo", "hydra_ex_tempo_3"},
      {"hydra_retroceder", "hydra_ex_retroceder_21"},
      {"hydra_colapso"},
      {"hydra_aniquilacao", "hydra_ex_aniquilacao_5"},
      {"hydra_eclipse", "hydra_ex_eclipse_8"},
      {"hydra_genese", "hydra_ex_genese_14"},
      {"hydra_inversao_gravidade", "hydra_ex_inversao_gravidade_40"}};

  /** Todos os nomes de modelo de Hidra (para registrar as camadas). */
  public static java.util.List<String> allModelNames() {
    java.util.List<String> all = new java.util.ArrayList<>();
    for (String[] g : GLYPH_MODELS) all.addAll(java.util.Arrays.asList(g));
    return all;
  }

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

  /**
   * Modelo da Hidra pelo glifo e pela semente: o do glifo (base ou uma variante, sorteada pela semente), ou {@code null}
   * para o modelo procedural (sem glifo).
   */
  public static String modelName(long seed, int glyph) {
    if (glyph < 0 || glyph >= GLYPH_MODELS.length) return null;
    String[] list = GLYPH_MODELS[glyph];
    return list[(int) Math.floorMod(mix(seed, 0, 1), (long) list.length)];
  }

  /** Paleta da Hidra: depende da semente e do glifo (o glifo desloca o sorteio). */
  public static int paletteIndex(long seed, int glyph) {
    return (int) Math.floorMod(mix(seed, glyph, 2), (long) PALETTES.length);
  }

  public static float[] palette(long seed, int glyph) { return PALETTES[paletteIndex(seed, glyph)]; }
}
