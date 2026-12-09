package com.arcane.client.render;

/**
 * Movimento puro (sem classe do cliente, para testar em JUnit) da Sombra Brincalhona. O {@link PlayfulShadowRenderer} so
 * desenha o que sai daqui. Tudo e funcao do tempo em ticks (com a fracao do quadro), sem estado e sem sorteio.
 * Tres fases ({@link Phase}): sobe do chao (windup), pula ao redor do alvo (sustain), achata e afunda (resolve).
 * Todos os numeros sao provisorios e NAO foram vistos em jogo (docs/PERGUNTAS.md, "Revamp visual").
 */
public final class ShadowMotion {
  private ShadowMotion() {}

  public enum Phase { WINDUP, SUSTAIN, RESOLVE }

  /** Ticks em que a sombra sobe do chao e ticks em que achata e afunda no fim. */
  public static final int WINDUP_TICKS = 8;
  public static final int RESOLVE_TICKS = 10;
  /** Raio da orbita ao redor do alvo (blocos) e velocidade (rad por tick, a mesma da particula antiga). */
  public static final double ORBIT_RADIUS = 0.9;
  public static final double ORBIT_SPEED = 0.15;
  /** Cada pulo dura 12 ticks e sobe ate esta altura (blocos, antes da escala do modelo). */
  public static final int HOP_TICKS = 12;
  public static final double HOP_HEIGHT = 0.35;
  /** Ao tocar o chao o corpo achata ate esta escala em Y e alarga o quanto falta para 1 (multiplicador em XZ). */
  public static final float LAND_SQUASH_Y = 0.72f;
  public static final float LAND_STRETCH_XZ = 1.18f;
  /** Janela, em fracao do pulo, em que o achatamento do pouso acontece. */
  public static final double LAND_WINDOW = 0.2;
  /** Na resolucao: escala final em Y, alargamento em XZ e quanto afunda no chao (blocos). */
  public static final float FLATTEN_Y = 0.12f;
  public static final float FLATTEN_XZ = 1.35f;
  public static final double SINK_DEPTH = 0.25;
  /** Olhar: a cada {@link #LOOK_PERIOD} ticks, durante {@link #LOOK_HOLD} deles, a sombra olha para o alvo; senao para onde anda. */
  public static final int LOOK_PERIOD = 60;
  public static final int LOOK_HOLD = 18;
  public static final int LOOK_BLEND = 6;
  /** Piscar: a cada ~3 s os olhos fecham por {@link #BLINK_TICKS} ticks (escala em Y dos olhos ate {@link #BLINK_MIN}). */
  public static final int BLINK_PERIOD = 60;
  public static final int BLINK_TICKS = 5;
  public static final float BLINK_MIN = 0.1f;
  /** Balanco das orelhas e da cauda (radianos) e suas frequencias (rad por tick). */
  public static final float EAR_SWAY = 0.30f;
  public static final float EAR_FREQ = 0.45f;
  public static final float TAIL_SWAY = 0.50f;
  public static final float TAIL_FREQ = 0.60f;

  /** Janelas efetivas: duracoes curtas dividem o tempo entre subida e fim, sem sobrepor. */
  public static int windupTicks(int duration) { return Math.max(0, Math.min(WINDUP_TICKS, duration / 2)); }

  public static int resolveTicks(int duration) { return Math.max(0, Math.min(RESOLVE_TICKS, duration - windupTicks(duration))); }

  public static Phase phase(float t, int duration) {
    if (t < windupTicks(duration)) return Phase.WINDUP;
    if (t >= duration - resolveTicks(duration)) return Phase.RESOLVE;
    return Phase.SUSTAIN;
  }

  /** Escala geral de 0 a 1: sobe no windup (curva suave), 1 no sustain, volta a 0 no resolve. */
  public static float scale(float t, int duration) {
    int windup = windupTicks(duration), resolve = resolveTicks(duration);
    if (t <= 0f) return 0f;
    if (t >= duration) return 0f;
    if (windup > 0 && t < windup) return smooth(t / windup);
    if (resolve > 0 && t > duration - resolve) return smooth((duration - t) / resolve);
    return 1f;
  }

  /** Progresso da resolucao de 0 (comeco) a 1 (fim); 0 antes dela. */
  public static float resolveProgress(float t, int duration) {
    int resolve = resolveTicks(duration);
    if (resolve <= 0) return 0f;
    return clamp01((t - (duration - resolve)) / resolve);
  }

  /**
   * Altura do pulo em blocos: {@code |sin|} do ciclo de {@link #HOP_TICKS} ticks (contado a partir do fim da subida), em
   * [0, HOP_HEIGHT]; zero na subida e some aos poucos na resolucao.
   */
  public static double hopHeight(float t, int duration) {
    if (phase(t, duration) == Phase.WINDUP) return 0.0;
    double hop = Math.abs(Math.sin(Math.PI * (t - windupTicks(duration)) / HOP_TICKS)) * HOP_HEIGHT;
    return hop * (1f - smooth(resolveProgress(t, duration)));
  }

  /** Quanto o pouso achata: 0 no ar, 1 no instante em que toca o chao; so no sustain. */
  public static float landing(float t, int duration) {
    if (phase(t, duration) != Phase.SUSTAIN) return 0f;
    double cycle = ((t - windupTicks(duration)) / HOP_TICKS) % 1.0; // 0 e 1 = no chao
    double near = Math.min(cycle, 1.0 - cycle); // distancia ao chao, em fracao do pulo
    return near >= LAND_WINDOW ? 0f : (float) (1.0 - near / LAND_WINDOW);
  }

  /** Escala em Y do corpo: pouso achata e a resolucao esmaga ate {@link #FLATTEN_Y}. */
  public static float scaleY(float t, int duration) {
    float land = landing(t, duration);
    float y = 1f - land * (1f - LAND_SQUASH_Y);
    float r = resolveProgress(t, duration);
    return y * (1f - r * (1f - FLATTEN_Y));
  }

  /** Escala em XZ do corpo (alarga onde achata). */
  public static float scaleXZ(float t, int duration) {
    float land = landing(t, duration);
    float xz = 1f + land * (LAND_STRETCH_XZ - 1f);
    float r = resolveProgress(t, duration);
    return xz * (1f + r * (FLATTEN_XZ - 1f));
  }

  /** Quanto o corpo afunda (blocos, valor positivo): so na resolucao. */
  public static double sink(float t, int duration) {
    return SINK_DEPTH * smooth(resolveProgress(t, duration));
  }

  /** Angulo da orbita (radianos); a fase inicial vem da semente do pacote para duas sombras nao andarem juntas. */
  public static double orbitAngle(float t, double phase) { return phase + t * ORBIT_SPEED; }

  /** Deslocamento horizontal {x, z} em relacao ao alvo. */
  public static double[] orbitOffset(float t, double phase) {
    double a = orbitAngle(t, phase);
    return new double[] {Math.cos(a) * ORBIT_RADIUS, Math.sin(a) * ORBIT_RADIUS};
  }

  /**
   * Rotacao em Y (graus, convencao de entidade: 0 olha para +Z) para olhar para onde anda (tangente da orbita) ou para o
   * alvo, com mistura suave entre os dois.
   */
  public static float yawDegrees(float t, double phase) {
    double a = orbitAngle(t, phase);
    // posicao relativa (cos a, sin a); a tangente anda para (-sin a, cos a); o alvo esta em (-cos a, -sin a)
    float walk = yawOf(-Math.sin(a), Math.cos(a));
    float target = yawOf(-Math.cos(a), -Math.sin(a));
    float w = lookTargetWeight(t);
    float delta = wrapDegrees(target - walk);
    return walk + delta * w;
  }

  /** Peso (0 a 1) do olhar voltado ao alvo no instante {@code t}. */
  public static float lookTargetWeight(float t) {
    float cycle = ((t % LOOK_PERIOD) + LOOK_PERIOD) % LOOK_PERIOD;
    if (cycle < LOOK_BLEND) return smooth(cycle / LOOK_BLEND);
    if (cycle < LOOK_HOLD) return 1f;
    if (cycle < LOOK_HOLD + LOOK_BLEND) return smooth(1f - (cycle - LOOK_HOLD) / LOOK_BLEND);
    return 0f;
  }

  /** Escala em Y dos olhos: 1 aberto, ate {@link #BLINK_MIN} no meio do piscar. */
  public static float blink(float t) {
    float cycle = ((t % BLINK_PERIOD) + BLINK_PERIOD) % BLINK_PERIOD;
    float start = BLINK_PERIOD - BLINK_TICKS;
    if (cycle < start) return 1f;
    float k = (cycle - start) / BLINK_TICKS; // 0 a 1
    float closed = 1f - Math.abs(2f * k - 1f); // 0 -> 1 -> 0
    return 1f - closed * (1f - BLINK_MIN);
  }

  /** Balanco da orelha (a esquerda e a direita andam em oposicao) e da cauda, em radianos. */
  public static float earSway(float t, boolean left) {
    return (float) Math.sin(t * EAR_FREQ + (left ? 0.0 : Math.PI * 0.7)) * EAR_SWAY;
  }

  public static float tailSway(float t) { return (float) Math.sin(t * TAIL_FREQ) * TAIL_SWAY; }

  static float yawOf(double dirX, double dirZ) { return (float) Math.toDegrees(Math.atan2(-dirX, dirZ)); }

  static float wrapDegrees(float d) {
    d %= 360f;
    if (d >= 180f) d -= 360f;
    if (d < -180f) d += 360f;
    return d;
  }

  static float smooth(float x) {
    x = clamp01(x);
    return x * x * (3f - 2f * x);
  }

  static float clamp01(float x) { return x < 0f ? 0f : Math.min(x, 1f); }
}
