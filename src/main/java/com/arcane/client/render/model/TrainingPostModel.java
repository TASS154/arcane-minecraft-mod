package com.arcane.client.render.model;

import com.arcane.entity.ArcaneDummyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;
import java.util.Set;

/**
 * Poste de treino (ossos de {@code models/entity/training_post.json}, feito no Blockbench): base, poste, barra
 * transversal e cabeca redonda de madeira, mais tres placas que o nivel de armadura liga ({@link TrainingPlates}).
 * Sem animacao de membros; a madeira sai sem tinta e as placas numa segunda passada com a cor do nivel.
 * NAO visto em jogo.
 */
@OnlyIn(Dist.CLIENT)
public final class TrainingPostModel extends EntityModel<ArcaneDummyEntity> {
  public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("arcane", "training_post"), "main");
  public static final ResourceLocation TEXTURE = new ResourceLocation("arcane", "textures/entity/training_post.png");
  /** Ossos de madeira (sempre visiveis). */
  public static final List<String> WOOD_BONES = List.of("base", "post", "crossbar", "head");
  /** Os ossos que o modelo deve ter (o JUnit confere o JSON contra esta lista). */
  public static final List<String> BONES = List.of("base", "post", "crossbar", "head", "plate_chest", "plate_shoulders", "plate_helm");

  private final ModelPart root;
  private final ModelPart[] wood;
  private final ModelPart[] plates = new ModelPart[TrainingPlates.Plate.values().length];
  private int tier;

  public TrainingPostModel(ModelPart root) {
    this.root = root;
    this.wood = new ModelPart[WOOD_BONES.size()];
    for (int i = 0; i < wood.length; i++) wood[i] = root.getChild(WOOD_BONES.get(i));
    for (TrainingPlates.Plate plate : TrainingPlates.Plate.values()) plates[plate.ordinal()] = root.getChild(plate.bone());
  }

  @Override
  public void setupAnim(ArcaneDummyEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    this.tier = entity.armorTier();
  }

  /** Liga so as placas do nivel (ModelPart.visible). Testavel sem renderizar. */
  public void applyTier(int tier) {
    this.tier = tier;
    Set<TrainingPlates.Plate> shown = TrainingPlates.platesFor(tier);
    for (TrainingPlates.Plate plate : TrainingPlates.Plate.values()) plates[plate.ordinal()].visible = shown.contains(plate);
  }

  public boolean plateVisible(TrainingPlates.Plate plate) { return plates[plate.ordinal()].visible; }

  @Override
  public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
    applyTier(tier);
    boolean[] plateWas = new boolean[plates.length];
    for (int i = 0; i < plates.length; i++) plateWas[i] = plates[i].visible;
    // passada 1: madeira sem tinta (placas escondidas)
    for (ModelPart p : plates) p.visible = false;
    root.render(pose, buffer, light, overlay, r, g, b, a);
    // passada 2: so as placas do nivel, com a cor dele
    for (int i = 0; i < plates.length; i++) plates[i].visible = plateWas[i];
    if (TrainingPlates.platesFor(tier).isEmpty()) return;
    for (ModelPart p : wood) p.visible = false;
    root.render(pose, buffer, light, overlay, r * TrainingPlates.channel(tier, 0), g * TrainingPlates.channel(tier, 1),
        b * TrainingPlates.channel(tier, 2), a);
    for (ModelPart p : wood) p.visible = true;
  }
}
