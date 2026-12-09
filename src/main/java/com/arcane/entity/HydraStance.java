package com.arcane.entity;

import net.minecraft.world.phys.Vec3;

/**
 * Apoios das patas da Hidra (logica pura, sem classes de cliente, para o renderer e para os testes). Cada pata tem um
 * ponto de apoio no chao. Quando o corpo anda, a pata so troca de apoio quando o apoio se afasta do ponto de descanso
 * mais que o limite de passo; a troca e interpolada (a pata sobe, avanca e desce), nunca um salto. O corpo acompanha a
 * altura do terreno pela media dos apoios, entao nao fica flutuando sobre um ponto so.
 *
 * <p>Distancias em ESCALAS da Hidra (multiplicadas pela escala do estagio), para o passo crescer junto com o bicho.
 */
public final class HydraStance {
  public static final int LEGS = 4;
  /** Descanso de cada pata no modelo (px): x e z; 0 e 1 sao as da frente, 2 e 3 as de tras (x negativo = lado direito). */
  public static final int[][] LEG_POS = {{-11, -20}, {11, -20}, {-8, 19}, {8, 19}};

  /**
   * Parametros (vem da config central, {@code ArcaneConfig.HYDRA_FOOT_*}): raio do descanso (multiplica a abertura das
   * patas), limite de passo, duracao do passo, altura da pata no passo e quanto o corpo pode subir ou descer para
   * seguir o terreno; tudo em escalas, exceto a duracao (ticks).
   */
  public record Params(double radius, double stepLimit, double stepTicks, double stepLift, double maxFollow) {
    public static final Params DEFAULT = new Params(1.0, 0.45, 8.0, 0.12, 0.8);

    /** Le a config central; se ela ainda nao carregou (ou nos testes sem mundo), usa o padrao. */
    public static Params fromConfig() {
      try {
        return new Params(com.arcane.config.ArcaneConfig.HYDRA_FOOT_RADIUS.get(), com.arcane.config.ArcaneConfig.HYDRA_STEP_LIMIT.get(),
            com.arcane.config.ArcaneConfig.HYDRA_STEP_TICKS.get(), com.arcane.config.ArcaneConfig.HYDRA_STEP_LIFT.get(),
            com.arcane.config.ArcaneConfig.HYDRA_BODY_FOLLOW.get());
      } catch (IllegalStateException | NullPointerException e) {
        return DEFAULT;
      }
    }
  }

  /** Altura do chao numa coluna: o primeiro apoio sob {@code aroundY} (mais ou menos o alcance da pata). */
  public interface Ground { double heightAt(double x, double z, double aroundY); }

  private final double[] fx = new double[LEGS], fz = new double[LEGS], fy = new double[LEGS];
  private final double[] sx = new double[LEGS], sz = new double[LEGS], sy = new double[LEGS];
  private final double[] tx = new double[LEGS], tz = new double[LEGS], ty = new double[LEGS];
  private final double[] prog = {1, 1, 1, 1};
  private final double[] restX = new double[LEGS], restZ = new double[LEGS];
  private boolean ready;
  private int steps;
  private double scale = 1;
  private Params params = Params.DEFAULT;

  private static double smooth(double t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }

  /** Quantas trocas de apoio ja comecaram (para os testes). */
  public int steps() { return steps; }

  public boolean stepping(int i) { return prog[i] < 1; }

  private int steppingCount() {
    int c = 0;
    for (int i = 0; i < LEGS; i++) if (prog[i] < 1) c++;
    return c;
  }

  /** Ponto de descanso da pata i para este corpo (mundo, so x e z). */
  private void rest(double bx, double bz, float yaw) {
    for (int i = 0; i < LEGS; i++) {
      Vec3 o = HydraNeck.toWorld(LEG_POS[i][0] * params.radius(), 0, LEG_POS[i][1] * params.radius(), yaw, scale);
      restX[i] = bx + o.x;
      restZ[i] = bz + o.z;
    }
  }

  /**
   * Avanca a simulacao. {@code ticks} e o tempo desde a chamada anterior; {@code (bx, by, bz)} e a posicao da entidade
   * (os pes dela) e {@code yaw} a guinada do corpo.
   */
  public void update(double bx, double by, double bz, float yaw, double scale, double ticks, Params p, Ground g) {
    this.scale = scale;
    this.params = p;
    rest(bx, bz, yaw);
    double limit = p.stepLimit() * scale;
    if (!ready) {
      for (int i = 0; i < LEGS; i++) plant(i, restX[i], restZ[i], g.heightAt(restX[i], restZ[i], by));
      ready = true;
      return;
    }
    // teleporte (ou queda longa): planta tudo de novo, sem passo
    boolean far = false;
    for (int i = 0; i < LEGS; i++) if (Math.hypot(restX[i] - fx[i], restZ[i] - fz[i]) > limit * 6 + scale) far = true;
    if (far) {
      for (int i = 0; i < LEGS; i++) plant(i, restX[i], restZ[i], g.heightAt(restX[i], restZ[i], by));
      return;
    }
    for (int i = 0; i < LEGS; i++) {
      if (prog[i] >= 1) continue;
      prog[i] += ticks / Math.max(1.0, p.stepTicks());
      if (prog[i] >= 1) plant(i, tx[i], tz[i], ty[i]);
    }
    for (int i = 0; i < LEGS; i++) {
      if (prog[i] < 1) continue;
      double d = Math.hypot(restX[i] - fx[i], restZ[i] - fz[i]);
      if (d <= limit) continue;
      boolean must = d > limit * 2;
      // sempre sobram patas no chao: no maximo uma no ar por vez, e nunca duas do mesmo lado
      if (!must && (steppingCount() >= 1 || prog[i ^ 2] < 1)) continue;
      if (must && steppingCount() >= 3) continue;
      double dx = restX[i] - fx[i], dz = restZ[i] - fz[i], len = Math.max(1e-6, Math.hypot(dx, dz));
      double lead = 0.4 * limit; // pousa um pouco a frente do descanso (o corpo continua andando)
      double nx = restX[i] + dx / len * lead, nz = restZ[i] + dz / len * lead;
      sx[i] = fx[i]; sz[i] = fz[i]; sy[i] = fy[i];
      tx[i] = nx; tz[i] = nz; ty[i] = g.heightAt(nx, nz, by);
      prog[i] = 0;
      steps++;
    }
  }

  private void plant(int i, double x, double z, double y) {
    fx[i] = x; fz[i] = z; fy[i] = y;
    prog[i] = 1;
  }

  /** Posicao atual da pata i (mundo); no passo, interpolada, com a pata levantada em arco. */
  public Vec3 foot(int i) {
    if (prog[i] >= 1) return new Vec3(fx[i], fy[i], fz[i]);
    double t = smooth(prog[i]);
    double lift = Math.sin(Math.PI * Math.max(0, Math.min(1, prog[i]))) * params.stepLift() * scale;
    return new Vec3(sx[i] + (tx[i] - sx[i]) * t, sy[i] + (ty[i] - sy[i]) * t + lift, sz[i] + (tz[i] - sz[i]) * t);
  }

  /** Altura do chao sob a pata i (sem o arco do passo). */
  public double groundY(int i) {
    return prog[i] >= 1 ? fy[i] : sy[i] + (ty[i] - sy[i]) * smooth(prog[i]);
  }

  /** Altura media do chao sob as quatro patas: onde o corpo deve estar. */
  public double averageGround() {
    double s = 0;
    for (int i = 0; i < LEGS; i++) s += groundY(i);
    return s / LEGS;
  }

  /**
   * Quanto o corpo desloca em relacao a entidade (blocos, +cima): a media dos apoios menos a altura dos pes da
   * entidade, limitada por {@code maxFollow} escalas (no ar, em queda ou empurrada, o corpo nao segue o chao longe).
   */
  public double bodyOffset(double entityY) {
    double m = params.maxFollow() * scale;
    return Math.max(-m, Math.min(m, averageGround() - entityY));
  }

  /** Deslocamento horizontal da pata em relacao ao descanso, em blocos (mundo): positivo = adiante do descanso, ao longo da frente. */
  public double aheadOfRest(int i, float yaw) {
    Vec3 f = foot(i);
    Vec3 fwd = Vec3.directionFromRotation(0f, yaw);
    return (f.x - restX[i]) * fwd.x + (f.z - restZ[i]) * fwd.z;
  }

  public double restX(int i) { return restX[i]; }

  public double restZ(int i) { return restZ[i]; }
}
