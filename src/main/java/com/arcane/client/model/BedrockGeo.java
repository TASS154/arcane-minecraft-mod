package com.arcane.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Carrega um export Bedrock do Blockbench ({@code assets/arcane/geo/<nome>.geo.json}) em tempo de execucao e monta a
 * camada de modelo do Minecraft Java (sem GeckoLib e sem classe gerada). Importado por {@code tools/import_blockbench.py}.
 *
 * <p>Conversao (Bedrock -> Java): o Bedrock cresce para cima em y e o Java para baixo, com o chao em y = 24; entao
 * pivo_java = (x, 24 - y, z) e cada caixa vira addBox(ox - px, py - oy - sy, oz - pz, sx, sy, sz). A rotacao de uma bone
 * NAO troca de sinal: a rotacao do Bedrock ja segue a convencao do Java (x positivo inclina a frente para baixo, y positivo vira
 * para a direita do bicho, z positivo...), igual a da cabeca nos modelos do vanilla; conferido contra o .bbmodel (o Blockbench
 * guarda x e y com o sinal trocado em relacao ao export) e pelo desenho (pescoco sobe, patas abrem para fora). Os UVs de caixa (texOffs) sao os mesmos. Cada bone vira um PartDefinition filho
 * do seu pai. A frente do modelo e -Z nos dois.
 */
public final class BedrockGeo {
  private BedrockGeo() {}

  /** Uma bone do export, na ordem pai antes de filho. */
  public record Bone(String name, String parent) {}

  /** Modelo lido: a camada, a hierarquia de bones e o topo do tronco (blocos), usado para dimensionar o modelo. */
  public record Model(LayerDefinition layer, List<Bone> bones, float bodyTopBlocks, float heightBlocks, Map<String, float[]> pivots) {
    /** Altura (blocos) do pivo de uma bone no modelo em repouso (0 se nao existe): ex. o quadril de uma pata. */
    public float pivotHeightBlocks(String bone) {
      float[] p = pivots.get(bone);
      return p == null ? 0f : p[1] / 16f;
    }
  }

  private static final Map<String, Model> CACHE = new HashMap<>();

  /** Le o JSON do classpath; usado tambem pelos testes. */
  public static JsonObject readJson(String path) throws IOException {
    try (InputStream in = BedrockGeo.class.getResourceAsStream(path)) {
      if (in == null) throw new IOException("recurso nao encontrado: " + path);
      return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
    }
  }

  public static synchronized Model model(String name) {
    return CACHE.computeIfAbsent(name, n -> {
      try {
        return parse(readJson("/assets/arcane/geo/" + n + ".geo.json"));
      } catch (IOException e) {
        throw new IllegalStateException("modelo " + n + ": " + e.getMessage(), e);
      }
    });
  }

  public static LayerDefinition layer(String name) { return model(name).layer(); }

  /** Todas as bones do modelo baked, por nome. */
  public static Map<String, ModelPart> index(String name, ModelPart root) {
    Map<String, ModelPart> m = new LinkedHashMap<>();
    for (Bone b : model(name).bones()) {
      ModelPart parent = b.parent() == null ? root : m.get(b.parent());
      m.put(b.name(), parent.getChild(b.name()));
    }
    return m;
  }

  private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

  static Model parse(JsonObject doc) {
    JsonObject geo = doc.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
    JsonObject desc = geo.getAsJsonObject("description");
    int tw = desc.get("texture_width").getAsInt(), th = desc.get("texture_height").getAsInt();
    JsonArray bones = geo.getAsJsonArray("bones");
    Map<String, JsonObject> byName = new LinkedHashMap<>();
    for (JsonElement e : bones) byName.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject());
    List<JsonObject> order = new ArrayList<>();
    java.util.Set<String> done = new java.util.HashSet<>();
    for (JsonObject b : byName.values()) visit(b, byName, done, order);

    MeshDefinition mesh = new MeshDefinition();
    Map<String, PartDefinition> defs = new HashMap<>();
    List<Bone> list = new ArrayList<>();
    float bodyTop = 0, top = 0;
    Map<String, float[]> pivots = new HashMap<>();
    for (JsonObject b : order) {
      String name = b.get("name").getAsString();
      String parent = b.has("parent") ? b.get("parent").getAsString() : null;
      JsonArray pv = b.has("pivot") ? b.getAsJsonArray("pivot") : null;
      float px = pv == null ? 0 : f(pv, 0), py = pv == null ? 0 : f(pv, 1), pz = pv == null ? 0 : f(pv, 2);
      pivots.put(name, new float[] {px, py, pz});
      float jx = px, jy = 24 - py, jz = pz;
      float ox = jx, oy = jy, oz = jz;
      PartDefinition parentDef = mesh.getRoot();
      if (parent != null) {
        JsonObject pb = byName.get(parent);
        JsonArray ppv = pb.has("pivot") ? pb.getAsJsonArray("pivot") : null;
        float qx = ppv == null ? 0 : f(ppv, 0), qy = ppv == null ? 0 : 24 - f(ppv, 1), qz = ppv == null ? 0 : f(ppv, 2);
        ox = jx - qx; oy = jy - qy; oz = jz - qz;
        parentDef = defs.get(parent);
      }
      CubeListBuilder cubes = CubeListBuilder.create();
      if (b.has("cubes")) {
        for (JsonElement ce : b.getAsJsonArray("cubes")) {
          JsonObject c = ce.getAsJsonObject();
          JsonArray o = c.getAsJsonArray("origin"), s = c.getAsJsonArray("size"), uv = c.getAsJsonArray("uv");
          cubes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
              .addBox(f(o, 0) - px, py - f(o, 1) - f(s, 1), f(o, 2) - pz, f(s, 0), f(s, 1), f(s, 2));
          float cy = f(o, 1) + f(s, 1);
          top = Math.max(top, cy);
          if (name.equals("chest") || name.equals("waist") || name.equals("pelvis") || name.equals("torso")) bodyTop = Math.max(bodyTop, cy);
        }
      }
      PartPose pose = PartPose.offset(ox, oy, oz);
      if (b.has("rotation")) {
        JsonArray r = b.getAsJsonArray("rotation");
        pose = PartPose.offsetAndRotation(ox, oy, oz, (float) Math.toRadians(f(r, 0)), (float) Math.toRadians(f(r, 1)), (float) Math.toRadians(f(r, 2)));
      }
      defs.put(name, parentDef.addOrReplaceChild(name, cubes, pose));
      list.add(new Bone(name, parent));
    }
    if (bodyTop <= 0) bodyTop = top;
    return new Model(LayerDefinition.create(mesh, tw, th), List.copyOf(list), bodyTop / 16f, top / 16f, Map.copyOf(pivots));
  }

  private static void visit(JsonObject b, Map<String, JsonObject> byName, java.util.Set<String> done, List<JsonObject> order) {
    String name = b.get("name").getAsString();
    if (done.contains(name)) return;
    if (b.has("parent")) visit(byName.get(b.get("parent").getAsString()), byName, done, order);
    done.add(name);
    order.add(b);
  }
}
