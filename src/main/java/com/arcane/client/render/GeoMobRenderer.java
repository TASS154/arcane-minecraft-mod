package com.arcane.client.render;

import com.arcane.client.model.GeoModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderer de uma criatura com modelo e animacoes do Blockbench ({@link GeoModels}); a morte e a do clipe, sem tombar. */
public class GeoMobRenderer<T extends Mob> extends MobRenderer<T, GeoModel<T>> {
  private final GeoModels.Def def;
  private final java.util.function.ToDoubleFunction<T> extraScale;

  public GeoMobRenderer(EntityRendererProvider.Context ctx, GeoModels.Def def, GeoModel.Animator<T> animator) {
    this(ctx, def, animator, e -> 1.0);
  }

  /** {@code extraScale}: fator por entidade sobre a escala do modelo (nivel do invocado). */
  public GeoMobRenderer(EntityRendererProvider.Context ctx, GeoModels.Def def, GeoModel.Animator<T> animator,
                        java.util.function.ToDoubleFunction<T> extraScale) {
    super(ctx, new GeoModel<>(def.name(), ctx.bakeLayer(GeoModels.layer(def.name())), animator), def.shadow());
    this.def = def;
    this.extraScale = extraScale;
    addLayer(new GeoGlowLayer<>(this, GeoModels.glows(def.name()), (e, age) -> 0.8 + 0.2 * net.minecraft.util.Mth.sin(age * 0.08f)));
  }

  @Override
  public ResourceLocation getTextureLocation(T entity) { return GeoModels.texture(def.name()); }

  @Override
  protected void scale(T entity, PoseStack pose, float partial) {
    float s = def.scale() * (float) extraScale.applyAsDouble(entity);
    pose.scale(s, s, s);
    this.shadowRadius = def.shadow() * (float) extraScale.applyAsDouble(entity);
  }

  @Override
  protected float getFlipDegrees(T entity) { return 0f; }
}
