package com.arcane.client.render;

import com.arcane.client.model.GeoModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

import java.util.List;
import java.util.function.ToDoubleBiFunction;

/** Camadas luminosas de um modelo do Blockbench (olhos, veias, cristais), sempre no brilho maximo; o brilho pulsa pela funcao dada. */
public final class GeoGlowLayer<T extends Mob> extends RenderLayer<T, GeoModel<T>> {
  private final List<ResourceLocation> textures;
  private final ToDoubleBiFunction<T, Float> pulse;

  public GeoGlowLayer(RenderLayerParent<T, GeoModel<T>> parent, List<ResourceLocation> textures, ToDoubleBiFunction<T, Float> pulse) {
    super(parent);
    this.textures = textures;
    this.pulse = pulse;
  }

  @Override
  public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float limb, float limbAmount, float partial,
                     float age, float yaw, float pitch) {
    if (e.isInvisible()) return;
    float p = (float) pulse.applyAsDouble(e, age);
    for (ResourceLocation t : textures) {
      getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(t)), 15728640, OverlayTexture.NO_OVERLAY, p, p, p, 1f);
    }
  }
}
