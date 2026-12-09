package com.arcane.client.render;

import com.arcane.client.model.BedrockGeo;
import com.arcane.client.model.GeoModel;
import com.arcane.entity.HydraEntity;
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
    super(ctx, new GeoModel<>(name, ctx.bakeLayer(GeoModels.layer(name)), HydraGeoRenderer::animate), 1.2f);
    this.name = name;
    this.ratio = GeoModels.HYDRA_BODY_REF_BLOCKS / Math.max(0.5f, BedrockGeo.model(name).bodyTopBlocks());
    addLayer(new GeoGlowLayer<>(this, GeoModels.glows(name),
        (e, age) -> e.flag(HydraEntity.F_BERSERK) ? 1.0 : 0.7 + 0.3 * Mth.sin(age * 0.1f)));
    // este renderer nao e registrado (o HydraRenderer o usa por dentro), entao a camada de Petrificar entra aqui
    addLayer(new PetrifyLayer<>(this));
  }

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

  /** Suaviza o olhar de cada cabeca (por entidade). */
  private static final Map<Long, Float> LOOK = new HashMap<>();

  private static void animate(GeoModel<HydraEntity> m, HydraEntity e, float limb, float limbAmount, float age, float headYaw, float headPitch) {
    float sec = age / 20f;
    boolean dying = e.flag(HydraEntity.F_DYING) || e.deathTime > 0;
    boolean biting = false;
    for (int i = 0; i < HydraEntity.MAX_HEADS; i++) if (e.headBiting(i)) biting = true;
    if (dying) m.play("death", e.deathTime / 20f, 1f);
    else if (e.sealed() || e.flag(HydraEntity.F_WEAK)) m.play("stunned", sec, 1f);
    else if (e.power() != 0 || biting) m.play("attack", sec % Math.max(0.1f, m.length("attack")), 1f);
    else m.play("idle", sec, 1f);
    if (LOOK.size() > 256) LOOK.clear();
    int n = e.heads();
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
        want = Mth.clamp(rel, -0.9f, 0.9f) * 0.5f;
      }
      long key = (long) e.getId() * 16 + i;
      float cur = LOOK.getOrDefault(key, 0f);
      cur += (want - cur) * 0.1f;
      LOOK.put(key, cur);
      int segs = 0;
      while (m.bone("neck" + i + "_" + segs) != null) segs++;
      for (int k = 0; k < segs; k++) m.rot("neck" + i + "_" + k, 0f, cur / segs, 0f);
    }
  }
}
