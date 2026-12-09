package com.arcane.client.render.model;

import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Monta a {@link LayerDefinition} de um modelo Bedrock do Blockbench ({@code assets/arcane/models/entity/<id>.json}).
 * O 1.20.1 nao tem carregador de modelo de entidade em JSON, e {@code RegisterLayerDefinitions} roda antes dos recursos:
 * por isso le direto do classpath (um pacote de recursos nao sobrescreve estes modelos).
 */
@OnlyIn(Dist.CLIENT)
public final class BedrockModelLoader {
  /** Pasta dos modelos dentro do jar. */
  public static final String FOLDER = "/assets/arcane/models/entity/";

  private BedrockModelLoader() {}

  public static LayerDefinition load(String id) {
    return build(read(id), id);
  }

  /** O texto do JSON do modelo, lido do classpath; erro com o nome do arquivo. */
  public static String read(String id) {
    String path = FOLDER + id + ".json";
    try (InputStream in = BedrockModelLoader.class.getResourceAsStream(path)) {
      if (in == null) throw new IllegalStateException("modelo nao encontrado no classpath: " + path);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("nao consegui ler o modelo " + path, e);
    }
  }

  public static LayerDefinition build(String json, String id) {
    BedrockGeometry.Geometry geometry;
    try {
      geometry = BedrockGeometry.parse(json);
    } catch (IllegalArgumentException e) {
      throw new IllegalStateException("modelo invalido " + FOLDER + id + ".json: " + e.getMessage(), e);
    }
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();
    Map<String, PartDefinition> parts = new HashMap<>();
    List<BedrockGeometry.Bone> pending = new ArrayList<>(geometry.bones());
    while (!pending.isEmpty()) {
      boolean progress = false;
      for (Iterator<BedrockGeometry.Bone> it = pending.iterator(); it.hasNext(); ) {
        BedrockGeometry.Bone bone = it.next();
        PartDefinition parent = bone.parent() == null ? root : parts.get(bone.parent());
        if (parent == null) continue; // o pai ainda nao entrou
        CubeListBuilder cubes = CubeListBuilder.create();
        for (BedrockGeometry.Box box : bone.boxes()) {
          cubes.texOffs(box.u(), box.v()).mirror(box.mirror()).addBox(box.min()[0], box.min()[1], box.min()[2],
              box.size()[0], box.size()[1], box.size()[2], new CubeDeformation(box.inflate()));
        }
        parts.put(bone.name(), parent.addOrReplaceChild(bone.name(), cubes,
            PartPose.offset(bone.offset()[0], bone.offset()[1], bone.offset()[2])));
        it.remove();
        progress = true;
      }
      if (!progress) throw new IllegalStateException("modelo invalido " + FOLDER + id + ".json: ciclo de ossos");
    }
    return LayerDefinition.create(mesh, geometry.texW(), geometry.texH());
  }
}
