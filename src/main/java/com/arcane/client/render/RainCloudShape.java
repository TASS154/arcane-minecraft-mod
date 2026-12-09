package com.arcane.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Geometria pura da nuvem de chuva (forma Chuva): onde ficam os puffs de nevoa, onde nascem os riscos de chuva, quantos
 * cabem na qualidade escolhida e as curvas das tres fases (a nuvem se forma, sustenta e se dissolve). Sem nada do jogo,
 * para testar em JUnit. Tudo e deterministico pela semente. O {@link RainCloudRenderer} so desenha o que sai daqui.
 *
 * <p>Numeros provisorios de aparencia (ver docs/PERGUNTAS.md, "Revamp visual"): NAO vistos em jogo.
 */
public final class RainCloudShape {
  private RainCloudShape() {}

  // ---- fases (ticks)
  /** A nuvem se forma em cerca de 1 s: os puffs nascem do centro para a borda e a chuva comeca na segunda metade. */
  public static final int FORM_TICKS = 20;
  /** Dissolucao: a chuva enfraquece e o disco da base some. */
  public static final int DISSOLVE_TICKS = 24;

  // ---- puffs de nevoa (particulas da familia mist, na altura da nuvem)
  public static final double PUFFS_PER_BLOCK = 2.0;
  public static final int MIN_PUFFS = 4, MAX_PUFFS = 48;
  /** Espalhamento vertical dos puffs em torno da altura da nuvem, em blocos. */
  public static final double PUFF_THICKNESS = 1.2;
  /** Cada puff nasce de novo a cada tanto, ate faltar {@link #MIST_STOP_BEFORE_END} ticks para a nuvem acabar. */
  public static final int MIST_RESPAWN_TICKS = 40, MIST_STOP_BEFORE_END = 40;
  /** Os puffs cobrem um pouco menos que o raio da chuva (a borda fica com o disco). */
  public static final double PUFF_REACH = 0.92;
  /**
   * Escala do puff pelo raio da nuvem, com piso e teto. A particula mist mede cerca de {@code tamanho do elemento (0,1)
   * x escala x 1,6} de meia largura e ainda cresce ate 1,7x: com raio 5 (escala 6,5) o puff acaba com cerca de 3,5 blocos.
   */
  public static final float PUFF_SCALE_PER_BLOCK = 1.3f, PUFF_SCALE_MIN = 4.0f, PUFF_SCALE_MAX = 14.0f;

  // ---- riscos de chuva (quads geometricos gerados no cliente)
  /** Riscos novos por tick: densidade por bloco quadrado de nuvem, com teto duro. */
  public static final double DROPS_PER_BLOCK2 = 0.45;
  public static final int MAX_DROPS_PER_TICK = 48;
  /** Orcamento de FxSettings.maxPerCast() em riscos por tick: o teto e maxPerCast / este divisor (400 -> 50). */
  public static final int DROP_BUDGET_DIVISOR = 8;
  /** Velocidade de queda (blocos por tick) e comprimento do risco (blocos), sorteados entre min e max. */
  public static final double DROP_SPEED_MIN = 0.85, DROP_SPEED_MAX = 1.25;
  public static final double DROP_LENGTH_MIN = 0.9, DROP_LENGTH_MAX = 1.6;
  /** Largura do risco (blocos) e chance de um risco que chega ao chao virar respingo. */
  public static final double DROP_WIDTH = 0.05;
  public static final double SPLASH_CHANCE = 0.3;

  // ---- disco da base da nuvem
  public static final int DISC_SEGMENTS = 24, DISC_MIN_SEGMENTS = 12;
  /** Alfa do centro do disco (a borda e 0). */
  public static final float DISC_ALPHA = 0.26f;

  /** Fase da nuvem. */
  public enum Phase { FORMING, SUSTAIN, DISSOLVING }

  /** Um puff: posicao relativa ao centro (x, z) e a altura da nuvem (y); {@code spawnTick} = quando nasce a primeira vez. */
  public record Puff(double dx, double dy, double dz, int spawnTick) {}

  /** Um risco de chuva novo: posicao relativa ao centro, velocidade e comprimento. */
  public record Drop(double dx, double dz, double speed, double length) {}

  // ------------------------------------------------------------------ contagens (limitadas pela qualidade)
  /** Puffs da nuvem: linear no raio, escalado pela qualidade (0,25 a 2), entre {@link #MIN_PUFFS} e {@link #MAX_PUFFS}. */
  public static int puffCount(double radius, double quality) {
    double q = clamp(quality, 0.25, 2.0);
    int base = (int) Math.ceil(Math.max(0.0, radius) * PUFFS_PER_BLOCK * q);
    return Math.max(MIN_PUFFS, Math.min(MAX_PUFFS, base));
  }

  /** Riscos novos por tick no pico da chuva: pela area, escalado pela qualidade, limitado pelo orcamento e pelo teto. */
  public static int dropsPerTick(double radius, double quality, int maxPerCast) {
    double q = clamp(quality, 0.25, 2.0);
    int base = (int) Math.round(Math.PI * radius * radius * DROPS_PER_BLOCK2 * q);
    int budget = Math.max(1, maxPerCast / DROP_BUDGET_DIVISOR);
    return Math.max(1, Math.min(Math.min(MAX_DROPS_PER_TICK, budget), base));
  }

  /** Segmentos do disco da base, pela qualidade. */
  public static int discSegments(double quality) {
    return Math.max(DISC_MIN_SEGMENTS, (int) Math.round(DISC_SEGMENTS * clamp(quality, 0.5, 1.5)));
  }

  /** Escala do puff para o raio da nuvem. */
  public static float puffScale(double radius) {
    return (float) clamp(radius * PUFF_SCALE_PER_BLOCK, PUFF_SCALE_MIN, PUFF_SCALE_MAX);
  }

  // ------------------------------------------------------------------ geometria
  /**
   * Puffs em espiral (angulo dourado): cobertura uniforme do disco sem agrupar, mais um pouco de ruido da semente.
   * Os do centro nascem primeiro e os da borda por ultimo, dentro de {@link #FORM_TICKS}.
   */
  public static List<Puff> puffs(long seed, double radius, int count) {
    Random rnd = new Random(mix(seed, 0x9E3779B97F4A7C15L));
    double turn = rnd.nextDouble() * Math.PI * 2.0;
    List<Puff> out = new ArrayList<>(count);
    for (int i = 0; i < count; i++) {
      double reach = Math.sqrt((i + 0.5) / count);
      double r = radius * PUFF_REACH * reach;
      double a = turn + i * 2.399963229728653 + (rnd.nextDouble() - 0.5) * 0.4;
      double dy = (rnd.nextDouble() - 0.5) * PUFF_THICKNESS;
      out.add(new Puff(Math.cos(a) * r, dy, Math.sin(a) * r, (int) Math.round(reach * FORM_TICKS * 0.8)));
    }
    return out;
  }

  /** Riscos de chuva que nascem no tick {@code tick}: pontos uniformes no disco, velocidade e comprimento sorteados. */
  public static List<Drop> drops(long seed, int tick, double radius, int count) {
    Random rnd = new Random(mix(seed, tick * 0xD1B54A32D192ED03L + 1));
    List<Drop> out = new ArrayList<>(Math.max(0, count));
    for (int i = 0; i < count; i++) {
      double a = rnd.nextDouble() * Math.PI * 2.0;
      double r = radius * Math.sqrt(rnd.nextDouble());
      double speed = DROP_SPEED_MIN + rnd.nextDouble() * (DROP_SPEED_MAX - DROP_SPEED_MIN);
      double length = DROP_LENGTH_MIN + rnd.nextDouble() * (DROP_LENGTH_MAX - DROP_LENGTH_MIN);
      out.add(new Drop(Math.cos(a) * r, Math.sin(a) * r, speed, length));
    }
    return out;
  }

  /** O puff nasce neste tick? Primeira vez em {@code spawnTick}, depois a cada {@link #MIST_RESPAWN_TICKS}, ate perto do fim. */
  public static boolean puffSpawns(Puff p, int age, int duration) {
    if (age < p.spawnTick() || age > duration - MIST_STOP_BEFORE_END) return false;
    return (age - p.spawnTick()) % MIST_RESPAWN_TICKS == 0;
  }

  // ------------------------------------------------------------------ fases e curvas
  /** Forca da nuvem (0 a 1): sobe na formacao, fica em 1 no sustain e desce na dissolucao (curva suave). */
  public static float strength(float age, int duration) {
    int form = Math.min(FORM_TICKS, Math.max(1, duration / 2));
    int dissolve = Math.min(DISSOLVE_TICKS, Math.max(1, duration / 2));
    return Math.min(smooth(age / form), smooth((duration - age) / dissolve));
  }

  /** Intensidade da chuva (0 a 1): comeca na segunda metade da formacao e enfraquece nos ultimos ticks. */
  public static float rainIntensity(float age, int duration) {
    float start = FORM_TICKS * 0.5f;
    float up = clamp01((age - start) / (FORM_TICKS * 0.5f));
    float down = clamp01((duration - age) / (DISSOLVE_TICKS * 0.6f));
    return smooth(up) * smooth(down);
  }

  public static Phase phase(float age, int duration) {
    if (age < FORM_TICKS) return Phase.FORMING;
    if (age >= duration - DISSOLVE_TICKS) return Phase.DISSOLVING;
    return Phase.SUSTAIN;
  }

  /** Cor do puff e do disco: cinza de chuva puxado para a cor do elemento (35%). */
  public static int cloudTint(int rgb) {
    return mixRgb(0x9AA3AD, rgb, 0.35f);
  }

  /** Cor do risco de chuva: a cor do elemento clareada (40% de branco). */
  public static int streakTint(int rgb) {
    return mixRgb(rgb, 0xFFFFFF, 0.4f);
  }

  static int mixRgb(int a, int b, float t) {
    int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
    int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
    int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
    return (r << 16) | (g << 8) | bl;
  }

  static float smooth(float t) {
    float c = clamp01(t);
    return c * c * (3f - 2f * c);
  }

  static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }

  static double clamp(double v, double lo, double hi) { return v < lo ? lo : Math.min(v, hi); }

  private static long mix(long a, long b) {
    long h = a * 0x9E3779B97F4A7C15L + b;
    h ^= h >>> 32;
    h *= 0xD6E8FEB86659FD93L;
    h ^= h >>> 32;
    return h;
  }
}
