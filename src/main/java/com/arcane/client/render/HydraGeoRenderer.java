package com.arcane.client.render;

import com.arcane.client.model.BedrockGeo;
import com.arcane.client.model.GeoModel;
import com.arcane.entity.HydraEntity;
import com.arcane.entity.HydraGait;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * Hidra com modelo do Blockbench (um por glifo, ver {@code HydraLooks.GLYPH_MODELS}) e as animacoes do export (idle, attack,
 * stunned, death). O modelo tem um numero fixo de pescocos; cada cabeca do estagio que tem pescoco no modelo aparece
 * (as que faltam nao aparecem), as arrancadas somem e cada pescoco olha o alvo da sua cabeca. Textura e camada luminosa
 * (olhos, veias) do export. NAO visto em jogo.
 */
public class HydraGeoRenderer extends MobRenderer<HydraEntity, GeoModel<HydraEntity>> {
  private final String name;
  /** Fator que iguala o tronco deste modelo ao da Hidra procedural (ver {@link GeoModels#HYDRA_BODY_REF_BLOCKS}). */
  private final float ratio;

  public HydraGeoRenderer(EntityRendererProvider.Context ctx, String name) {
    super(ctx, new GeoModel<>(name, ctx.bakeLayer(GeoModels.layer(name)), (m, e, limb, limbAmount, age, headYaw, headPitch) ->
        animate(name, m, e, age)), 1.2f);
    this.name = name;
    this.ratio = ratioOf(name);
    addLayer(new GeoGlowLayer<>(this, GeoModels.glows(name),
        (e, age) -> e.flag(HydraEntity.F_BERSERK) ? 1.0 : 0.7 + 0.3 * Mth.sin(age * 0.1f)));
    // este renderer nao e registrado (o HydraRenderer o usa por dentro), entao a camada de Petrificar entra aqui
    addLayer(new PetrifyLayer<>(this));
  }

  /** Fator que iguala o tronco deste modelo ao da Hidra procedural. */
  static float ratioOf(String name) { return GeoModels.HYDRA_BODY_REF_BLOCKS / Math.max(0.5f, BedrockGeo.model(name).bodyTopBlocks()); }

  @Override
  public ResourceLocation getTextureLocation(HydraEntity e) { return GeoModels.texture(name); }

  @Override
  protected float getFlipDegrees(HydraEntity e) { return 0f; }

  @Override
  protected void scale(HydraEntity e, PoseStack pose, float partial) {
    float s = HydraEntity.scaleFor(e.stage()) * ratio;
    if (e.deathTime > 0) {
      float f = Math.min(1f, (e.deathTime + partial) / HydraEntity.DEATH_TICKS);
      s *= 1f - f * f * 0.85f;
    }
    pose.scale(s, s, s);
    this.shadowRadius = 1.2f * s;
  }

  /** Estado de pose de cada Hidra no cliente: ciclo do passo e pesos suaves (andar, rugir, soprar, atordoar, morrer, golpe, bocas). */
  private static final class State {
    double lastAge = -1, cycle, walk, roar, breath, stunned, dying, attackW, attackStart = -1, look[] = new double[HydraEntity.MAX_HEADS], jaw[] = new double[HydraEntity.MAX_HEADS];
  }

  private static final Map<Integer, State> STATES = new HashMap<>();

  /** Blocos por tick a partir dos quais o andar tem amplitude cheia. */
  private static final double WALK_FULL_BLOCKS_PER_TICK = 0.08;
  /** Passo minimo (blocos por ciclo), para uma Hidra pequena nao tremer. */
  private static final double MIN_STRIDE_BLOCKS = 0.4;
  /** O corpo anda a no maximo 50 graus de olhar por pescoco para o alvo. */
  private static final float LOOK_MAX = 0.9f;

  private static void animate(String name, GeoModel<HydraEntity> m, HydraEntity e, float age) {
    if (STATES.size() > 256) STATES.clear();
    State st = STATES.computeIfAbsent(e.getId(), k -> new State());
    double dt = st.lastAge < 0 || age < st.lastAge || age - st.lastAge > 10 ? 0 : age - st.lastAge;
    st.lastAge = age;
    HydraGait.Params p = HydraGait.Params.fromConfig();
    boolean dying = e.flag(HydraEntity.F_DYING) || e.deathTime > 0;
    boolean stunned = !dying && (e.sealed() || e.flag(HydraEntity.F_WEAK));
    int n = e.heads();

    // andar: o ciclo avanca com a distancia andada
    double bpt = Math.hypot(e.getX() - e.xo, e.getZ() - e.zo);
    boolean still = dying || stunned;
    st.walk = HydraGait.approach(st.walk, still ? 0 : HydraGait.walkAmount(bpt, WALK_FULL_BLOCKS_PER_TICK), dt, p.poseRate());
    float renderScale = HydraEntity.scaleFor(e.stage()) * ratioOf(name);
    double legLen = Math.max(0.2, BedrockGeo.model(name).pivotHeightBlocks("leg0") * renderScale);
    double stride = Math.max(MIN_STRIDE_BLOCKS, p.strideLegLengths() * legLen);
    if (!still) st.cycle = (st.cycle + HydraGait.cycleAdvance(bpt * dt, stride)) % 1.0;

    // rugir, soprar, golpe e bocas: alvos pelo estado do servidor, suavizados
    int power = e.power();
    boolean roar = power == HydraEntity.ROAR || e.flag(HydraEntity.F_AWAKEN) || e.idleAction() == HydraEntity.IDLE_ROAR;
    boolean breath = power == HydraEntity.BREATH;
    boolean biting = false;
    for (int i = 0; i < n; i++) if (e.headBiting(i)) biting = true;
    st.roar = HydraGait.approach(st.roar, roar && !dying && !stunned ? 1 : 0, dt, p.poseRate());
    st.breath = HydraGait.approach(st.breath, breath && !dying && !stunned ? 1 : 0, dt, p.poseRate());
    st.stunned = HydraGait.approach(st.stunned, stunned ? 1 : 0, dt, p.poseRate());
    st.dying = HydraGait.approach(st.dying, dying ? 1 : 0, dt, p.poseRate());

    // golpe: o clipe attack toca uma vez por mordida, somado ao idle e com peso suave (sem pular de volta ao comeco)
    float len = Math.max(0.1f, m.length("attack"));
    if (biting && st.attackStart < 0) st.attackStart = age;
    double t = st.attackStart < 0 ? len : (age - st.attackStart) / 20.0;
    if (st.attackStart >= 0 && t >= len) {
      if (biting) { st.attackStart = age; t = 0; } else { st.attackStart = -1; t = len; }
    }
    st.attackW = HydraGait.approach(st.attackW, st.attackStart >= 0 && !dying && !stunned ? 1 : 0, dt, p.poseRate());

    // base: idle, atordoado ou morrendo, misturados por peso
    float sec = age / 20f;
    float wIdle = (float) ((1 - st.dying) * (1 - st.stunned));
    m.play("idle", sec, wIdle);
    m.play("stunned", sec, (float) ((1 - st.dying) * st.stunned));
    m.play("death", Math.max(0, e.deathTime) / 20f, (float) st.dying);
    m.playAdditive("attack", (float) t, (float) st.attackW);

    // pernas e corpo (andar proprio, procedural)
    double amp = st.walk;
    if (amp > 0.001) {
      for (int leg = 0; leg < HydraGait.LEGS; leg++) {
        float thigh = (float) Math.toRadians(HydraGait.thigh(leg, st.cycle, amp, p));
        float lift = (float) Math.toRadians(HydraGait.lift(leg, st.cycle, amp, p));
        float side = m.restXRot("shin" + leg) > 0 ? 1f : -1f; // dobra no sentido em que o joelho ja dobra
        m.rot("leg" + leg, thigh, 0f, 0f);
        m.rot("shin" + leg, side * lift, 0f, 0f);
        m.rot("meta" + leg, -side * lift * 0.6f, 0f, 0f);
      }
      float phase = (float) (2 * Math.PI * st.cycle);
      m.move("pelvis", 0f, (float) (-HydraGait.BODY_BOB_PX * amp * Math.abs(Mth.sin(phase))), 0f);
      m.rot("chest", 0f, 0f, (float) Math.toRadians(HydraGait.BODY_ROLL_DEG * amp) * Mth.sin(phase));
      for (int k = 0; m.bone("tail" + k) != null; k++) {
        m.rot("tail" + k, 0f, (float) Math.toRadians(HydraGait.TAIL_SWAY_DEG * amp) * Mth.sin(phase - 0.5f * k), 0f);
      }
    }

    // pescocos e cabecas: olhar o alvo, subir no rugido, abrir a boca
    float raise = (float) Math.min(1.0, st.roar + HydraGait.BREATH_RAISE * st.breath);
    for (int i = 0; ; i++) {
      ModelPart root = m.bone("neck" + i + "_0");
      if (root == null) break;
      root.visible = i < n && e.headAlive(i);
      if (!root.visible) continue;
      float want = 0f;
      var target = dying || e.sealed() ? null : e.level().getEntity(e.headTarget(i));
      if (target != null) {
        double dx = target.getX() - e.getX(), dz = target.getZ() - e.getZ();
        float rel = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f - e.yBodyRot) * Mth.DEG_TO_RAD;
        want = Mth.clamp(rel, -LOOK_MAX, LOOK_MAX) * 0.5f;
      }
      st.look[i] = HydraGait.approach(st.look[i], want, dt, 0.1);
      int segs = 0;
      while (m.bone("neck" + i + "_" + segs) != null) segs++;
      float lift = (float) Math.toRadians(p.roarNeckDeg()) * raise / segs; // xRot negativo = o pescoco sobe
      for (int k = 0; k < segs; k++) m.rot("neck" + i + "_" + k, -lift, (float) st.look[i] / segs, 0f);
      m.rot("head" + i, (float) -Math.toRadians(HydraGait.ROAR_HEAD_DEG) * raise, 0f, 0f);
      double jawWant = e.headBiting(i) ? HydraGait.JAW_BITE_RAD : Math.max(st.roar * HydraGait.JAW_ROAR_RAD, st.breath * HydraGait.JAW_BREATH_RAD);
      st.jaw[i] = HydraGait.approach(st.jaw[i], jawWant, dt, Math.max(0.3, p.poseRate()));
      m.rot("jaw" + i, (float) st.jaw[i], 0f, 0f);
    }
  }
}
