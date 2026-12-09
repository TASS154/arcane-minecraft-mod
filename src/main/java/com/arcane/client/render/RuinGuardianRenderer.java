package com.arcane.client.render;

import com.arcane.entity.RuinGuardianEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Map;

/**
 * Guardiao de Ruina: modelo PROPRIO (export do Blockbench {@code ruin_guardian.geo.json}, convertido para Java por
 * {@code tools/gen_geo_model.py} em {@link RuinGuardianGeo}), maior e de outro estilo que o humanoide de antes: ombros
 * largos, punhos de pedra, casca de gelo nos ombros, peito e coroa. As partes "shell_*" so aparecem com a casca de
 * pe; na janela de vulnerabilidade, so a pedra. Animacao procedural simples (andar, olhar, respirar, golpe); as
 * animacoes do .animation.json do Blockbench ainda NAO tocam. NAO visto em jogo.
 */
public class RuinGuardianRenderer extends MobRenderer<RuinGuardianEntity, RuinGuardianRenderer.GuardianModel> {
  public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("arcane", "ruin_guardian"), "main");
  private static final ResourceLocation TEXTURE = new ResourceLocation("arcane", "textures/entity/ruin_guardian.png");
  /** Escala do modelo (o export tem cerca de 4,4 blocos; a hitbox do Guardiao nao mudou). */
  static final float SCALE = 0.75f;

  public RuinGuardianRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new GuardianModel(ctx.bakeLayer(LAYER)), 1.1f);
  }

  @Override
  public ResourceLocation getTextureLocation(RuinGuardianEntity entity) { return TEXTURE; }

  @Override
  protected void scale(RuinGuardianEntity entity, PoseStack pose, float partialTick) { pose.scale(SCALE, SCALE, SCALE); }

  /** Modelo do export; as bones sao achadas pelo nome e as que faltarem (export novo) sao ignoradas. */
  public static final class GuardianModel extends HierarchicalModel<RuinGuardianEntity> {
    private final ModelPart root;
    private final Map<String, ModelPart> bones;
    private final java.util.List<ModelPart> shell = new java.util.ArrayList<>();

    public GuardianModel(ModelPart root) {
      this.root = root;
      this.bones = RuinGuardianGeo.index(root);
      bones.forEach((name, part) -> { if (name.startsWith("shell")) shell.add(part); });
    }

    @Override
    public ModelPart root() { return root; }

    @Override
    public void setupAnim(RuinGuardianEntity e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
      root.getAllParts().forEach(ModelPart::resetPose);
      boolean shellUp = e.shellUp();
      for (ModelPart s : shell) s.visible = shellUp;
      // andar pesado: pernas e bracos em oposicao
      float swing = limbSwing * 0.5f, amp = limbSwingAmount;
      float lw = Mth.cos(swing) * 0.6f * amp, rw = -lw;
      add("thigh_l", lw, 0, 0);
      add("thigh_r", rw, 0, 0);
      add("shin_l", Math.max(0f, -Mth.sin(swing)) * 0.5f * amp, 0, 0);
      add("shin_r", Math.max(0f, Mth.sin(swing)) * 0.5f * amp, 0, 0);
      add("uarm_l", rw * 0.7f, 0, 0);
      add("uarm_r", lw * 0.7f, 0, 0);
      // respirar e olhar
      float breathe = Mth.sin(age * 0.06f);
      add("spine", breathe * 0.015f, 0, 0);
      add("chest", breathe * 0.02f, 0, 0);
      add("neck0", headPitch * Mth.DEG_TO_RAD * 0.3f, netHeadYaw * Mth.DEG_TO_RAD * 0.3f, 0);
      add("head", headPitch * Mth.DEG_TO_RAD * 0.5f, netHeadYaw * Mth.DEG_TO_RAD * 0.5f, 0);
      // golpe: o braco direito sobe e desce
      if (attackTime > 0f) {
        float a = Mth.sin(attackTime * Mth.PI);
        add("uarm_r", -1.9f * a, 0, 0);
        add("farm_r", -0.5f * a, 0, 0);
        add("spine", 0.15f * a, 0, 0);
      }
      // janela de vulnerabilidade: a pedra exposta, de cabeca baixa
      if (e.windowTicks() > 0) {
        add("head", 0.25f + Mth.sin(age * 0.3f) * 0.03f, 0, 0);
        add("neck0", 0.15f, 0, 0);
      }
    }

    private void add(String name, float x, float y, float z) {
      ModelPart p = bones.get(name);
      if (p == null) return;
      p.xRot += x;
      p.yRot += y;
      p.zRot += z;
    }
  }
}
