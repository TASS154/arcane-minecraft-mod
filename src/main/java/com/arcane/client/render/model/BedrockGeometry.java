package com.arcane.client.render.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Leitor puro (Gson, sem classe do cliente) do modelo Bedrock {@code "minecraft:geometry"} que o Blockbench exporta
 * (formato "bedrock"): ossos com {@code pivot} e cubos com {@code origin/size/uv} de caixa. Devolve tudo ja em espaco Java
 * ({@link Geometry}), pronto para o {@link BedrockModelLoader} montar a {@code LayerDefinition}.
 *
 * <p>Conversao (pixels; Bedrock: Y para cima, pes em y = 0, coordenadas absolutas e X espelhado pelo Blockbench; Java: Y para
 * baixo, pes em y = 24, relativo ao pivo do pai):
 * <ol>
 *   <li>desfaz o espelho de X: {@code P = (-pivot.x, pivot.y, pivot.z)} e {@code from.x = -(origin.x + size.x)};</li>
 *   <li>offset do osso: sem pai {@code (P.x, 24 - P.y, P.z)}; com pai de pivo {@code Q}: {@code (P.x - Q.x, Q.y - P.y, P.z - Q.z)};</li>
 *   <li>caixa relativa ao pivo: {@code x0 = from.x - P.x}, {@code y0 = P.y - (origin.y + size.y)}, {@code z0 = origin.z - P.z}.</li>
 * </ol>
 * A primeira versao RECUSA rotacao estatica (de osso ou de cubo) e UV por face: toda rotacao e animada em codigo.
 */
public final class BedrockGeometry {
  private BedrockGeometry() {}

  /** Caixa em espaco Java: {@code min} relativo ao pivo do osso, {@code size} em pixels, UV de caixa em {@code (u, v)}. */
  public record Box(int u, int v, float[] min, float[] size, float inflate, boolean mirror) {}

  /** Osso em espaco Java: {@code offset} relativo ao pai (ou aos pes, sem pai); {@code parent} e null na raiz. */
  public record Bone(String name, String parent, float[] offset, List<Box> boxes) {}

  public record Geometry(String identifier, int texW, int texH, List<Bone> bones) {
    public Bone bone(String name) {
      for (Bone b : bones) if (b.name().equals(name)) return b;
      return null;
    }
  }

  /** Le o texto JSON; qualquer defeito vira {@link IllegalArgumentException} com a causa em portugues. */
  public static Geometry parse(String json) {
    JsonObject root;
    try {
      JsonElement parsed = JsonParser.parseString(json);
      if (!parsed.isJsonObject()) throw new IllegalArgumentException("a raiz nao e um objeto");
      root = parsed.getAsJsonObject();
    } catch (com.google.gson.JsonParseException e) {
      throw new IllegalArgumentException("JSON invalido: " + e.getMessage(), e);
    }
    if (!root.has("minecraft:geometry") || !root.get("minecraft:geometry").isJsonArray()
        || root.getAsJsonArray("minecraft:geometry").isEmpty()) {
      throw new IllegalArgumentException("falta o array \"minecraft:geometry\"");
    }
    JsonObject geo = obj(root.getAsJsonArray("minecraft:geometry").get(0), "minecraft:geometry[0]");
    JsonObject description = obj(geo.get("description"), "description");
    String identifier = string(description, "identifier", "description");
    int texW = integer(description, "texture_width", "description");
    int texH = integer(description, "texture_height", "description");
    if (texW <= 0 || texH <= 0) throw new IllegalArgumentException("texture_width/texture_height devem ser positivos");

    JsonArray rawBones = geo.has("bones") && geo.get("bones").isJsonArray() ? geo.getAsJsonArray("bones") : new JsonArray();
    Map<String, JsonObject> byName = new LinkedHashMap<>();
    for (JsonElement e : rawBones) {
      JsonObject b = obj(e, "bones[]");
      String name = string(b, "name", "bone");
      if (byName.put(name, b) != null) throw new IllegalArgumentException("osso repetido: " + name);
    }
    Map<String, float[]> pivots = new HashMap<>();
    for (var e : byName.entrySet()) {
      rejectRotation(e.getValue().get("rotation"), "osso " + e.getKey());
      pivots.put(e.getKey(), unmirroredPivot(e.getValue(), "osso " + e.getKey()));
    }

    List<Bone> bones = new ArrayList<>();
    for (var e : byName.entrySet()) {
      String name = e.getKey();
      JsonObject b = e.getValue();
      String parent = b.has("parent") ? string(b, "parent", "osso " + name) : null;
      float[] p = pivots.get(name);
      float[] offset;
      if (parent == null) {
        offset = new float[] {p[0], 24f - p[1], p[2]};
      } else {
        float[] q = pivots.get(parent);
        if (q == null) throw new IllegalArgumentException("osso " + name + ": pai desconhecido " + parent);
        offset = new float[] {p[0] - q[0], q[1] - p[1], p[2] - q[2]};
      }
      List<Box> boxes = new ArrayList<>();
      if (b.has("cubes")) {
        JsonArray cubes = b.get("cubes").isJsonArray() ? b.getAsJsonArray("cubes") : null;
        if (cubes == null) throw new IllegalArgumentException("osso " + name + ": \"cubes\" deve ser um array");
        for (JsonElement c : cubes) boxes.add(box(obj(c, "cubo de " + name), p, name));
      }
      bones.add(new Bone(name, parent, offset, List.copyOf(boxes)));
    }
    return new Geometry(identifier, texW, texH, List.copyOf(bones));
  }

  private static Box box(JsonObject c, float[] pivot, String bone) {
    String where = "cubo de " + bone;
    rejectRotation(c.get("rotation"), where);
    float[] origin = floats(c, "origin", where), size = floats(c, "size", where);
    if (size[0] <= 0 || size[1] <= 0 || size[2] <= 0) throw new IllegalArgumentException(where + ": tamanho deve ser positivo");
    if (!c.has("uv") || !c.get("uv").isJsonArray()) {
      throw new IllegalArgumentException(where + ": so UV de caixa ([u, v]); UV por face nao e aceito");
    }
    JsonArray uv = c.getAsJsonArray("uv");
    if (uv.size() != 2) throw new IllegalArgumentException(where + ": uv deve ter 2 numeros");
    float fromX = -(origin[0] + size[0]);
    float[] min = {fromX - pivot[0], pivot[1] - (origin[1] + size[1]), origin[2] - pivot[2]};
    float inflate = c.has("inflate") ? c.get("inflate").getAsFloat() : 0f;
    boolean mirror = c.has("mirror") && c.get("mirror").getAsBoolean();
    return new Box(uv.get(0).getAsInt(), uv.get(1).getAsInt(), min, size, inflate, mirror);
  }

  private static float[] unmirroredPivot(JsonObject b, String where) {
    float[] pivot = b.has("pivot") ? floats(b, "pivot", where) : new float[] {0, 0, 0};
    return new float[] {-pivot[0], pivot[1], pivot[2]};
  }

  private static void rejectRotation(JsonElement rotation, String where) {
    if (rotation == null || rotation.isJsonNull()) return;
    if (!rotation.isJsonArray() || rotation.getAsJsonArray().size() != 3) throw new IllegalArgumentException(where + ": rotation invalida");
    for (JsonElement v : rotation.getAsJsonArray()) {
      if (v.getAsFloat() != 0f) throw new IllegalArgumentException(where + ": rotacao estatica nao e aceita (anime em codigo)");
    }
  }

  private static JsonObject obj(JsonElement e, String where) {
    if (e == null || !e.isJsonObject()) throw new IllegalArgumentException(where + ": esperava um objeto");
    return e.getAsJsonObject();
  }

  private static String string(JsonObject o, String key, String where) {
    if (!o.has(key) || !o.get(key).isJsonPrimitive()) throw new IllegalArgumentException(where + ": falta \"" + key + "\"");
    return o.get(key).getAsString();
  }

  private static int integer(JsonObject o, String key, String where) {
    if (!o.has(key) || !o.get(key).isJsonPrimitive()) throw new IllegalArgumentException(where + ": falta \"" + key + "\"");
    return o.get(key).getAsInt();
  }

  private static float[] floats(JsonObject o, String key, String where) {
    if (!o.has(key) || !o.get(key).isJsonArray() || o.getAsJsonArray(key).size() != 3) {
      throw new IllegalArgumentException(where + ": \"" + key + "\" deve ter 3 numeros");
    }
    JsonArray a = o.getAsJsonArray(key);
    return new float[] {a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
  }
}
