package com.arcane.client.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.HashMap;
import java.util.Map;

/** GERADO por tools/gen_geo_model.py a partir de models/export/ruin_guardian.geo.json (geometry.ruin_guardian). NAO edite a mao: rode o gerador de novo. */
public final class RuinGuardianGeo {
  private RuinGuardianGeo() {}

  public static LayerDefinition createLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition p = mesh.getRoot();
    PartDefinition b_root = p.addOrReplaceChild("root", CubeListBuilder.create(),
        PartPose.offset(0f, 24f, 0f));
    PartDefinition b_pelvis = b_root.addOrReplaceChild("pelvis", CubeListBuilder.create()
        .texOffs(174, 29).addBox(-8f, -4f, -6f, 16f, 8f, 12f),
        PartPose.offset(0f, -24f, 0f));
    PartDefinition b_thigh_l = b_pelvis.addOrReplaceChild("thigh_l", CubeListBuilder.create()
        .texOffs(82, 52).addBox(-4.75f, 0f, -4.75f, 9.5f, 9f, 9.5f),
        PartPose.offset(-5.5f, 4f, 0f));
    PartDefinition b_shin_l = b_thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
        .texOffs(47, 73).addBox(-3.7f, 0f, -3.7f, 7.4f, 8f, 7.4f)
        .texOffs(149, 91).addBox(-4.4f, 1.5f, -4.6f, 8.8f, 4f, 1f),
        PartPose.offset(0f, 9.4f, 0f));
    PartDefinition b_foot_l = b_shin_l.addOrReplaceChild("foot_l", CubeListBuilder.create()
        .texOffs(205, 52).addBox(-5f, -0.5f, -8f, 10f, 3.5f, 13f)
        .texOffs(191, 91).addBox(2f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f)
        .texOffs(200, 91).addBox(-1.2f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f)
        .texOffs(209, 91).addBox(-4.4f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f),
        PartPose.offset(0f, 8.4f, 0f));
    PartDefinition b_thigh_r = b_pelvis.addOrReplaceChild("thigh_r", CubeListBuilder.create()
        .texOffs(123, 52).addBox(-4.75f, 0f, -4.75f, 9.5f, 9f, 9.5f),
        PartPose.offset(5.5f, 4f, 0f));
    PartDefinition b_shin_r = b_thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
        .texOffs(76, 73).addBox(-3.7f, 0f, -3.7f, 7.4f, 8f, 7.4f)
        .texOffs(170, 91).addBox(-4.4f, 1.5f, -4.6f, 8.8f, 4f, 1f),
        PartPose.offset(0f, 9.4f, 0f));
    PartDefinition b_foot_r = b_shin_r.addOrReplaceChild("foot_r", CubeListBuilder.create()
        .texOffs(0, 73).addBox(-5f, -0.5f, -8f, 10f, 3.5f, 13f)
        .texOffs(218, 91).addBox(2f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f)
        .texOffs(227, 91).addBox(-1.2f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f)
        .texOffs(236, 91).addBox(-4.4f, -0.3f, -9.5f, 2.4f, 2.2f, 2.4f),
        PartPose.offset(0f, 8.4f, 0f));
    PartDefinition b_spine = b_pelvis.addOrReplaceChild("spine", CubeListBuilder.create()
        .texOffs(154, 0).addBox(-9f, -10f, -6.5f, 18f, 10f, 13f),
        PartPose.offset(0f, -4f, 0f));
    PartDefinition b_chest = b_spine.addOrReplaceChild("chest", CubeListBuilder.create()
        .texOffs(0, 0).addBox(-14f, -12f, -8f, 28f, 12f, 16f)
        .texOffs(105, 73).addBox(-9f, -14f, 5f, 18f, 12f, 3f)
        .texOffs(3, 0).addBox(-3f, -8f, -8.6f, 6f, 6f, 0.6f)
        .texOffs(38, 0).addBox(8f, -3f, -8.4f, 3f, 0.6f, 0.5f),
        PartPose.offset(0f, -10f, 0f));
    PartDefinition b_shell_chest = b_chest.addOrReplaceChild("shell_chest", CubeListBuilder.create()
        .texOffs(178, 0).addBox(-12f, -13f, -9.6f, 24f, 7f, 2.4f)
        .texOffs(231, 0).addBox(0.5f, -17f, 4f, 2.5f, 5f, 2.5f)
        .texOffs(169, 0).addBox(-3.5f, -19f, 4.5f, 2.5f, 7f, 2.5f),
        PartPose.offset(0f, 0f, 0f));
    PartDefinition b_neck0 = b_chest.addOrReplaceChild("neck0", CubeListBuilder.create()
        .texOffs(177, 73).addBox(-4f, -3f, -4f, 8f, 3f, 8f),
        PartPose.offset(0f, -12f, -1f));
    PartDefinition b_neck1 = b_neck0.addOrReplaceChild("neck1", CubeListBuilder.create()
        .texOffs(210, 73).addBox(-3.6f, -2.85f, -3.6f, 7.2f, 2.85f, 7.2f),
        PartPose.offset(0f, -3.25f, 0f));
    PartDefinition b_head = b_neck1.addOrReplaceChild("head", CubeListBuilder.create()
        .texOffs(131, 29).addBox(-5f, -10f, -5.5f, 10f, 10f, 11f)
        .texOffs(0, 101).addBox(-5.5f, -7f, -6.4f, 11f, 2f, 1.6f)
        .texOffs(29, 91).addBox(1.6f, -16f, -1f, 2.4f, 6f, 2.4f)
        .texOffs(122, 91).addBox(-3.9f, -13f, 0f, 2.4f, 3f, 2.4f)
        .texOffs(21, 0).addBox(-4f, -6.2f, -5.7f, 8f, 1.2f, 0.4f),
        PartPose.offset(0f, -6.5f, 0f));
    PartDefinition b_jaw = b_head.addOrReplaceChild("jaw", CubeListBuilder.create()
        .texOffs(0, 91).addBox(-3.5f, 0f, -5f, 7f, 2.2f, 7f),
        PartPose.offsetAndRotation(0f, -1.5f, 0f, -0.1f, 0f, 0f));
    PartDefinition b_shell_crown = b_head.addOrReplaceChild("shell_crown", CubeListBuilder.create()
        .texOffs(122, 0).addBox(-5.6f, -11.5f, -5.8f, 11.2f, 2f, 11.6f),
        PartPose.offset(0f, 0f, 0f));
    PartDefinition b_clav_l = b_chest.addOrReplaceChild("clav_l", CubeListBuilder.create()
        .texOffs(89, 0).addBox(-7.8f, -6f, -7.8f, 15.6f, 8f, 15.6f),
        PartPose.offset(-16f, -8f, 0f));
    PartDefinition b_shell_l = b_clav_l.addOrReplaceChild("shell_l", CubeListBuilder.create()
        .texOffs(0, 0).addBox(-8.45f, -8f, -8.45f, 16.9f, 2.5f, 16.9f),
        PartPose.offset(0f, 0f, 0f));
    PartDefinition b_uarm_l = b_clav_l.addOrReplaceChild("uarm_l", CubeListBuilder.create()
        .texOffs(0, 29).addBox(-5.2f, 0f, -5.2f, 10.4f, 12f, 10.4f),
        PartPose.offset(0f, 1f, 0f));
    PartDefinition b_farm_l = b_uarm_l.addOrReplaceChild("farm_l", CubeListBuilder.create()
        .texOffs(94, 29).addBox(-4.55f, 0f, -4.55f, 9.1f, 12f, 9.1f)
        .texOffs(0, 0).addBox(-0.5f, 2f, -4.98f, 1f, 9f, 0.4f),
        PartPose.offset(0f, 12.4f, 0f));
    PartDefinition b_fist_l = b_farm_l.addOrReplaceChild("fist_l", CubeListBuilder.create()
        .texOffs(41, 29).addBox(-6.5f, 0f, -6.5f, 13f, 9.1f, 13f),
        PartPose.offset(0f, 12.4f, 0f));
    PartDefinition b_fing_l00 = b_fist_l.addOrReplaceChild("fing_l00", CubeListBuilder.create()
        .texOffs(38, 91).addBox(-1.56f, 0f, -1.56f, 3.12f, 4f, 3.12f),
        PartPose.offsetAndRotation(4.42f, 9.1f, -5.2f, -0.25f, 0f, 0f));
    PartDefinition b_fing_l01 = b_fing_l00.addOrReplaceChild("fing_l01", CubeListBuilder.create()
        .texOffs(95, 91).addBox(-1.248f, 0f, -1.248f, 2.496f, 3.4f, 2.496f),
        PartPose.offset(0f, 3.8f, 0f));
    PartDefinition b_fing_l10 = b_fist_l.addOrReplaceChild("fing_l10", CubeListBuilder.create()
        .texOffs(51, 91).addBox(-1.56f, 0f, -1.56f, 3.12f, 4f, 3.12f),
        PartPose.offsetAndRotation(0f, 9.1f, -5.2f, -0.25f, 0f, 0f));
    PartDefinition b_fing_l11 = b_fing_l10.addOrReplaceChild("fing_l11", CubeListBuilder.create()
        .texOffs(104, 91).addBox(-1.248f, 0f, -1.248f, 2.496f, 3.4f, 2.496f),
        PartPose.offset(0f, 3.8f, 0f));
    PartDefinition b_fing_l20 = b_fist_l.addOrReplaceChild("fing_l20", CubeListBuilder.create()
        .texOffs(64, 91).addBox(-1.56f, 0f, -1.56f, 3.12f, 4f, 3.12f),
        PartPose.offsetAndRotation(-4.42f, 9.1f, -5.2f, -0.25f, 0f, 0f));
    PartDefinition b_fing_l21 = b_fing_l20.addOrReplaceChild("fing_l21", CubeListBuilder.create()
        .texOffs(113, 91).addBox(-1.248f, 0f, -1.248f, 2.496f, 3.4f, 2.496f),
        PartPose.offset(0f, 3.8f, 0f));
    PartDefinition b_clav_r = b_chest.addOrReplaceChild("clav_r", CubeListBuilder.create()
        .texOffs(0, 52).addBox(-6f, -6f, -6f, 12f, 8f, 12f),
        PartPose.offset(16f, -8f, 0f));
    PartDefinition b_shell_r = b_clav_r.addOrReplaceChild("shell_r", CubeListBuilder.create()
        .texOffs(69, 0).addBox(-6.5f, -8f, -6.5f, 13f, 2.5f, 13f),
        PartPose.offset(0f, 0f, 0f));
    PartDefinition b_uarm_r = b_clav_r.addOrReplaceChild("uarm_r", CubeListBuilder.create()
        .texOffs(49, 52).addBox(-4f, 0f, -4f, 8f, 12f, 8f),
        PartPose.offset(0f, 1f, 0f));
    PartDefinition b_farm_r = b_uarm_r.addOrReplaceChild("farm_r", CubeListBuilder.create()
        .texOffs(148, 73).addBox(-3.5f, 0f, -3.5f, 7f, 7f, 7f)
        .texOffs(18, 0).addBox(-0.5f, 2f, -3.9f, 1f, 4f, 0.4f),
        PartPose.offset(0f, 12.4f, 0f));
    PartDefinition b_fist_r = b_farm_r.addOrReplaceChild("fist_r", CubeListBuilder.create()
        .texOffs(164, 52).addBox(-5f, 0f, -5f, 10f, 7f, 10f),
        PartPose.offset(0f, 7.4f, 0f));
    PartDefinition b_fing_r00 = b_fist_r.addOrReplaceChild("fing_r00", CubeListBuilder.create()
        .texOffs(77, 91).addBox(-1.2f, 0f, -1.2f, 2.4f, 4f, 2.4f),
        PartPose.offsetAndRotation(3.4f, 7f, -4f, -0.25f, 0f, 0f));
    PartDefinition b_fing_r01 = b_fing_r00.addOrReplaceChild("fing_r01", CubeListBuilder.create()
        .texOffs(131, 91).addBox(-0.96f, 0f, -0.96f, 1.92f, 3.4f, 1.92f),
        PartPose.offset(0f, 3.8f, 0f));
    PartDefinition b_fing_r10 = b_fist_r.addOrReplaceChild("fing_r10", CubeListBuilder.create()
        .texOffs(86, 91).addBox(-1.2f, 0f, -1.2f, 2.4f, 4f, 2.4f),
        PartPose.offsetAndRotation(0f, 7f, -4f, -0.25f, 0f, 0f));
    PartDefinition b_fing_r11 = b_fing_r10.addOrReplaceChild("fing_r11", CubeListBuilder.create()
        .texOffs(140, 91).addBox(-0.96f, 0f, -0.96f, 1.92f, 3.4f, 1.92f),
        PartPose.offset(0f, 3.8f, 0f));
    return LayerDefinition.create(mesh, 256, 256);
  }

  /** Todas as bones do modelo baked, por nome. */
  public static Map<String, ModelPart> index(ModelPart root) {
    Map<String, ModelPart> m = new HashMap<>();
    ModelPart m_root = root.getChild("root");
    m.put("root", m_root);
    ModelPart m_pelvis = m_root.getChild("pelvis");
    m.put("pelvis", m_pelvis);
    ModelPart m_thigh_l = m_pelvis.getChild("thigh_l");
    m.put("thigh_l", m_thigh_l);
    ModelPart m_shin_l = m_thigh_l.getChild("shin_l");
    m.put("shin_l", m_shin_l);
    ModelPart m_foot_l = m_shin_l.getChild("foot_l");
    m.put("foot_l", m_foot_l);
    ModelPart m_thigh_r = m_pelvis.getChild("thigh_r");
    m.put("thigh_r", m_thigh_r);
    ModelPart m_shin_r = m_thigh_r.getChild("shin_r");
    m.put("shin_r", m_shin_r);
    ModelPart m_foot_r = m_shin_r.getChild("foot_r");
    m.put("foot_r", m_foot_r);
    ModelPart m_spine = m_pelvis.getChild("spine");
    m.put("spine", m_spine);
    ModelPart m_chest = m_spine.getChild("chest");
    m.put("chest", m_chest);
    ModelPart m_shell_chest = m_chest.getChild("shell_chest");
    m.put("shell_chest", m_shell_chest);
    ModelPart m_neck0 = m_chest.getChild("neck0");
    m.put("neck0", m_neck0);
    ModelPart m_neck1 = m_neck0.getChild("neck1");
    m.put("neck1", m_neck1);
    ModelPart m_head = m_neck1.getChild("head");
    m.put("head", m_head);
    ModelPart m_jaw = m_head.getChild("jaw");
    m.put("jaw", m_jaw);
    ModelPart m_shell_crown = m_head.getChild("shell_crown");
    m.put("shell_crown", m_shell_crown);
    ModelPart m_clav_l = m_chest.getChild("clav_l");
    m.put("clav_l", m_clav_l);
    ModelPart m_shell_l = m_clav_l.getChild("shell_l");
    m.put("shell_l", m_shell_l);
    ModelPart m_uarm_l = m_clav_l.getChild("uarm_l");
    m.put("uarm_l", m_uarm_l);
    ModelPart m_farm_l = m_uarm_l.getChild("farm_l");
    m.put("farm_l", m_farm_l);
    ModelPart m_fist_l = m_farm_l.getChild("fist_l");
    m.put("fist_l", m_fist_l);
    ModelPart m_fing_l00 = m_fist_l.getChild("fing_l00");
    m.put("fing_l00", m_fing_l00);
    ModelPart m_fing_l01 = m_fing_l00.getChild("fing_l01");
    m.put("fing_l01", m_fing_l01);
    ModelPart m_fing_l10 = m_fist_l.getChild("fing_l10");
    m.put("fing_l10", m_fing_l10);
    ModelPart m_fing_l11 = m_fing_l10.getChild("fing_l11");
    m.put("fing_l11", m_fing_l11);
    ModelPart m_fing_l20 = m_fist_l.getChild("fing_l20");
    m.put("fing_l20", m_fing_l20);
    ModelPart m_fing_l21 = m_fing_l20.getChild("fing_l21");
    m.put("fing_l21", m_fing_l21);
    ModelPart m_clav_r = m_chest.getChild("clav_r");
    m.put("clav_r", m_clav_r);
    ModelPart m_shell_r = m_clav_r.getChild("shell_r");
    m.put("shell_r", m_shell_r);
    ModelPart m_uarm_r = m_clav_r.getChild("uarm_r");
    m.put("uarm_r", m_uarm_r);
    ModelPart m_farm_r = m_uarm_r.getChild("farm_r");
    m.put("farm_r", m_farm_r);
    ModelPart m_fist_r = m_farm_r.getChild("fist_r");
    m.put("fist_r", m_fist_r);
    ModelPart m_fing_r00 = m_fist_r.getChild("fing_r00");
    m.put("fing_r00", m_fing_r00);
    ModelPart m_fing_r01 = m_fing_r00.getChild("fing_r01");
    m.put("fing_r01", m_fing_r01);
    ModelPart m_fing_r10 = m_fist_r.getChild("fing_r10");
    m.put("fing_r10", m_fing_r10);
    ModelPart m_fing_r11 = m_fing_r10.getChild("fing_r11");
    m.put("fing_r11", m_fing_r11);
    return m;
  }
}
