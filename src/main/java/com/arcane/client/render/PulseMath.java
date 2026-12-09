package com.arcane.client.render;

/**
 * Contas puras do pulso de bordas do Eco (sem nada do jogo, para testar em JUnit): o raio do anel pelo tempo, a faixa em
 * volta dele, o rastro que decai atras, o instante em que a frente passa por um ponto e o brilho das arestas depois disso.
 * O {@link EdgePulseRenderer} e o {@link EdgeSweep} so desenham o que sai daqui.
 *
 * <p>Tempos em ticks (20 por segundo). Numeros provisorios de aparencia (ver docs/PERGUNTAS.md, "Revamp visual"):
 * NAO vistos em jogo.
 */
public final class PulseMath {
  private PulseMath() {}

  /** O anel cresce de 0 ao raio final em cerca de 1,2 s (curva suave: sai rapido e chega devagar). */
  public static final float GROW_TICKS = 24f;
  /** O anel comeca a apagar aos 12 ticks e some em cerca de 1,5 s. */
  public static final float RING_FADE_START_TICKS = 12f, RING_LIFE_TICKS = 30f;
  /** Depois que a frente do anel passa por uma aresta, ela apaga aos poucos ao longo destes ticks (2 s). */
  public static final float EDGE_LINGER_TICKS = 40f;
  /** Meia largura da faixa do anel (blocos): proporcional ao raio final, com piso e teto. */
  public static final float BAND_PER_RADIUS = 0.08f, BAND_MIN = 0.45f, BAND_MAX = 1.6f;
  /** Comprimento do rastro (disco fino atras do anel), em blocos: proporcional ao raio final, com piso e teto. */
  public static final float TRAIL_PER_RADIUS = 0.35f, TRAIL_MIN = 2.0f, TRAIL_MAX = 8.0f;
  /** Orcamento de arestas por quadro (provisorio; FxSettings.quality() so o reduz, nunca o aumenta). */
  public static final int EDGE_BUDGET = 1500;
  /** Menor fracao do orcamento que a qualidade mais baixa deixa. */
  public static final double MIN_QUALITY = 0.25;
  /** Segmentos do anel em volta e do tubo do torus, pela qualidade. */
  public static final int RING_SEGMENTS = 48, RING_MIN_SEGMENTS = 24, RING_MAX_SEGMENTS = 72, TUBE_SEGMENTS = 6;
  /** Peso do rastro e da faixa no brilho do disco (e do contorno por post, que usa os mesmos: ver {@link #ringMask}). */
  public static final float TRAIL_WEIGHT = 0.7f, BAND_WEIGHT = 0.5f;
  /** Intensidade com "reduzir clarões" ligado. */
  public static final float REDUCED_FLASH_INTENSITY = 0.5f;

  /** Raio do anel no tick {@code age}: 0 no inicio, {@code finalRadius} em {@link #GROW_TICKS}, e fica ali. */
  public static float radiusAt(float age, float finalRadius) {
    float t = clamp01(age / GROW_TICKS);
    float inv = 1f - t;
    return Math.max(0f, finalRadius) * (1f - inv * inv * inv);
  }

  /** Alfa do anel (0 a 1): cheio no inicio, cai suave de {@link #RING_FADE_START_TICKS} a {@link #RING_LIFE_TICKS}. Antes de nascer, 0. */
  public static float ringAlpha(float age) {
    if (age < 0f) return 0f;
    return 1f - smooth((age - RING_FADE_START_TICKS) / (RING_LIFE_TICKS - RING_FADE_START_TICKS));
  }

  /** Meia largura da faixa do anel, em blocos. */
  public static float bandHalfWidth(float finalRadius) {
    return clamp(finalRadius * BAND_PER_RADIUS, BAND_MIN, BAND_MAX);
  }

  /** Comprimento do rastro do disco atras do anel, em blocos. */
  public static float trailLength(float finalRadius) {
    return clamp(finalRadius * TRAIL_PER_RADIUS, TRAIL_MIN, TRAIL_MAX);
  }

  /** Forca da faixa (gaussiana, 1 em cima do anel) a {@code dist} do centro com o anel em {@code ringRadius}. */
  public static float bandStrength(float dist, float ringRadius, float halfWidth) {
    float h = Math.max(1e-3f, halfWidth);
    float d = (dist - ringRadius) / h;
    return (float) Math.exp(-d * d);
  }

  /** Brilho do rastro a {@code behind} blocos atras do anel (0 se for a frente do anel): 1 junto dele, decai para tras. */
  public static float trailGlow(float behind, float trailLength) {
    if (behind < 0f) return 0f;
    return (float) Math.exp(-behind / Math.max(1e-3f, trailLength));
  }

  /**
   * Mascara do anel (0 a 1) a {@code dist} do centro: rastro atras da frente mais a faixa em volta dela. E o brilho do disco da
   * geometria e a mascara do contorno por post (o shader de {@code ArcanePost} faz a mesma conta com as mesmas constantes).
   */
  public static float ringMask(float dist, float ringRadius, float halfWidth, float trailLength) {
    return Math.min(1f, trailGlow(ringRadius - dist, trailLength) * TRAIL_WEIGHT + bandStrength(dist, ringRadius, halfWidth) * BAND_WEIGHT);
  }

  /**
   * Tick em que a frente do anel chega a {@code dist} blocos do centro (a inversa de {@link #radiusAt}). Pontos alem do
   * raio final (o Eco revela um cubo, nao uma esfera) acendem quando o anel termina de crescer.
   */
  public static float passTick(float dist, float finalRadius) {
    if (finalRadius <= 0f) return 0f;
    float f = clamp01(dist / finalRadius);
    return (float) (1.0 - Math.cbrt(1.0 - f)) * GROW_TICKS;
  }

  /** Brilho (0 a 1) de uma aresta que a frente atingiu no tick {@code pass}: 0 antes, 1 na hora, depois apaga aos poucos. */
  public static float edgeBrightness(float age, float pass) {
    float dt = age - pass;
    if (dt < 0f || dt >= EDGE_LINGER_TICKS) return 0f;
    float u = 1f - dt / EDGE_LINGER_TICKS;
    return u * u;
  }

  /** Vida total do pulso: o anel e a ultima aresta (a que acende no fim do crescimento) apagados. */
  public static float lifeTicks() {
    return Math.max(RING_LIFE_TICKS, GROW_TICKS + EDGE_LINGER_TICKS);
  }

  /** Arestas por quadro: {@link #EDGE_BUDGET} escalado pela qualidade de FxSettings (de 25% a 100%; nunca acima do orcamento). */
  public static int edgeBudget(double quality) {
    return (int) Math.round(EDGE_BUDGET * clamp(quality, MIN_QUALITY, 1.0));
  }

  /** Segmentos do anel em volta, pela qualidade. */
  public static int ringSegments(double quality) {
    return (int) Math.max(RING_MIN_SEGMENTS, Math.min(RING_MAX_SEGMENTS, Math.round(RING_SEGMENTS * clamp(quality, 0.5, 1.5))));
  }

  static float smooth(float t) {
    float c = clamp01(t);
    return c * c * (3f - 2f * c);
  }

  static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }

  static float clamp(float v, float lo, float hi) { return v < lo ? lo : Math.min(v, hi); }

  static double clamp(double v, double lo, double hi) { return v < lo ? lo : Math.min(v, hi); }
}
