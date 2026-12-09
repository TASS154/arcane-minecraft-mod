package com.arcane.client.render;

import com.arcane.client.model.GeoModel;
import com.arcane.entity.ArcaneGolemEntity;
import com.arcane.entity.RuinGuardianEntity;
import com.arcane.entity.SpectralWolfEntity;
import com.arcane.entity.StoneCrawlerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * Escolhe, por quadro, qual clipe do export do Blockbench toca em cada criatura (as animacoes sao as PROPRIAS do mod: nada
 * do vanilla). Andar escolhe entre walk e run pela velocidade; atacar toca o clipe "attack" pelo progresso do golpe; a morte
 * toca o clipe "death" pelo tempo de morte e segura a ultima pose. Os numeros de limiar ficam em {@link Tuning}.
 */
public final class GeoAnimators {
  private GeoAnimators() {}

  /** Limiares de apresentacao (nao mudam jogabilidade). */
  public static final class Tuning {
    private Tuning() {}
    /** Velocidade (blocos/tick) acima da qual o clipe de correr substitui o de andar. */
    public static final double RUN_SPEED = 0.2;
    /** Velocidade abaixo da qual a criatura esta parada (clipe idle). */
    public static final double MOVE_EPS = 0.005;
    /** Segundos do clipe de andar por bloco/tick de velocidade (mais rapido, passo mais rapido). */
    public static final float STRIDE_PER_SPEED = 1.0f;
    /** Rotacao maxima da cabeca (graus) ao olhar. */
    public static final float HEAD_LOOK_MAX = 40f;
  }

  private static double speed(Mob e) { return Math.hypot(e.getX() - e.xo, e.getZ() - e.zo); }

  /** Quanto do clipe de golpe ja passou (0..1), ou -1 sem golpe. */
  private static float swing(Mob e, float partial) { return e.attackAnim > 0f ? e.attackAnim : -1f; }

  private static void look(GeoModel<?> m, String bone, float yawDeg, float pitchDeg, float k) {
    float y = Mth.clamp(yawDeg, -Tuning.HEAD_LOOK_MAX, Tuning.HEAD_LOOK_MAX), p = Mth.clamp(pitchDeg, -Tuning.HEAD_LOOK_MAX, Tuning.HEAD_LOOK_MAX);
    m.rot(bone, p * Mth.DEG_TO_RAD * k, y * Mth.DEG_TO_RAD * k, 0f);
  }

  /** Clipe de andar/idle comum: tocado com peso pelo movimento. */
  private static void locomotion(GeoModel<?> m, Mob e, float sec, String idle, String walk, String run) {
    double v = speed(e);
    if (v < Tuning.MOVE_EPS) { m.play(idle, sec, 1f); return; }
    if (run != null && m.has(run) && v > Tuning.RUN_SPEED) m.play(run, sec * (float) Math.max(1.0, v / Tuning.RUN_SPEED), 1f);
    else m.play(walk, sec * (float) Math.max(0.6, v * 5.0 * Tuning.STRIDE_PER_SPEED), 1f);
  }

  public static void guardian(GeoModel<RuinGuardianEntity> m, RuinGuardianEntity e, float limb, float limbAmount, float age, float headYaw, float headPitch) {
    float sec = age / 20f;
    for (var b : m.bones().entrySet()) if (b.getKey().startsWith("shell")) b.getValue().visible = e.shellUp();
    if (e.deathTime > 0) { m.play("death", e.deathTime / 20f, 1f); return; }
    if (e.windowTicks() > 0) m.play("vulnerable", sec, 1f);
    else locomotion(m, e, sec, "idle", "walk", null);
    float a = swing(e, 0f);
    if (a >= 0f) m.play("attack", a * m.length("attack"), 1f);
    look(m, "head", headYaw, headPitch, 0.5f);
  }

  public static void crawler(GeoModel<StoneCrawlerEntity> m, StoneCrawlerEntity e, float limb, float limbAmount, float age, float headYaw, float headPitch) {
    float sec = age / 20f;
    if (e.deathTime > 0) { m.play("death", e.deathTime / 20f, 1f); return; }
    if (e.burrowed()) { m.play("burrow", e.burrowTicks() / 20f, 1f); return; }
    if (e.getTarget() != null && speed(e) > Tuning.MOVE_EPS) m.play("charge", sec, 1f);
    else locomotion(m, e, sec, "idle", "walk", null);
    float a = swing(e, 0f);
    if (a >= 0f) m.play("attack", a * m.length("attack"), 1f);
    look(m, "head", headYaw, headPitch, 0.5f);
  }

  public static void wolf(GeoModel<SpectralWolfEntity> m, SpectralWolfEntity e, float limb, float limbAmount, float age, float headYaw, float headPitch) {
    float sec = age / 20f;
    if (e.isInSittingPose()) m.play("idle", sec, 1f);
    else locomotion(m, e, sec, "idle", "walk", "run");
    float a = swing(e, 0f);
    if (a >= 0f) m.play("attack", a * m.length("attack"), 1f);
    look(m, "head", headYaw, headPitch, 0.6f);
  }

  public static void golem(GeoModel<ArcaneGolemEntity> m, ArcaneGolemEntity e, float limb, float limbAmount, float age, float headYaw, float headPitch) {
    float sec = age / 20f;
    locomotion(m, e, sec, "idle", "walk", "run");
    float a = swing(e, 0f);
    if (a >= 0f) m.play("attack", a * m.length("attack"), 1f);
    look(m, "head", headYaw, headPitch, 0.5f);
  }
}
