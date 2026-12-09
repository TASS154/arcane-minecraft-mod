package com.arcane.client.render.model;

import com.arcane.client.render.ShadowMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

/**
 * Modelo da Sombra Brincalhona (ossos de {@code models/entity/playful_shadow.json}, feito no Blockbench): corpo, olhos,
 * duas orelhas desiguais, dois pes e a cauda. Toda a animacao e procedural ({@link ShadowMotion}); o pulo e o achatamento
 * vao no {@code PoseStack} do renderer.
 */
@OnlyIn(Dist.CLIENT)
public final class PlayfulShadowModel extends Model {
  public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("arcane", "playful_shadow"), "main");
  public static final ResourceLocation TEXTURE = new ResourceLocation("arcane", "textures/entity/playful_shadow.png");
  /** Os ossos que o modelo deve ter (o JUnit confere o JSON contra esta lista). */
  public static final List<String> BONES = List.of("body", "eyes", "ear_left", "ear_right", "foot_left", "foot_right", "tail");

  private final ModelPart root, body, eyes, earLeft, earRight, footLeft, footRight, tail;

  public PlayfulShadowModel(ModelPart root) {
    super(RenderType::entityTranslucent);
    this.root = root;
    this.body = root.getChild("body");
    this.eyes = root.getChild("eyes");
    this.earLeft = root.getChild("ear_left");
    this.earRight = root.getChild("ear_right");
    this.footLeft = root.getChild("foot_left");
    this.footRight = root.getChild("foot_right");
    this.tail = root.getChild("tail");
  }

  /** Orelhas e cauda balancam e os olhos piscam; {@code t} em ticks com a fracao do quadro. */
  public void animate(float t) {
    earLeft.zRot = ShadowMotion.earSway(t, true);
    earRight.zRot = ShadowMotion.earSway(t, false);
    tail.yRot = ShadowMotion.tailSway(t);
    eyes.yScale = ShadowMotion.blink(t);
  }

  /** Corpo inteiro menos os olhos (passada translucida). */
  public void renderBody(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
    eyes.visible = false;
    root.render(pose, buffer, light, overlay, r, g, b, a);
    eyes.visible = true;
  }

  /** So os olhos (passada emissiva). */
  public void renderEyes(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
    boolean[] was = {body.visible, earLeft.visible, earRight.visible, footLeft.visible, footRight.visible, tail.visible};
    body.visible = earLeft.visible = earRight.visible = footLeft.visible = footRight.visible = tail.visible = false;
    root.render(pose, buffer, light, overlay, r, g, b, a);
    body.visible = was[0];
    earLeft.visible = was[1];
    earRight.visible = was[2];
    footLeft.visible = was[3];
    footRight.visible = was[4];
    tail.visible = was[5];
  }

  @Override
  public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
    root.render(pose, buffer, light, overlay, r, g, b, a);
  }
}
