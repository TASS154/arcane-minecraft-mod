package com.arcane.client;

import com.arcane.client.model.BedrockAnim;
import com.arcane.client.model.BedrockGeo;
import com.arcane.client.render.GeoModels;
import com.arcane.entity.HydraLooks;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Modelos do Blockbench integrados: geo e animacoes carregam, as bones que o codigo usa existem e as texturas estao no lugar. */
class GeoModelsTest {
  static final Path ASSETS = Path.of("src/main/resources/assets/arcane");

  static List<String> hydraModels() { return HydraLooks.allModelNames(); }

  @Test
  void everyGlyphHasItsOwnModel() {
    assertEquals(7, HydraLooks.GLYPH_MODELS.length);
    for (int g = 0; g < 7; g++) {
      assertTrue(HydraLooks.GLYPH_MODELS[g].length >= 1);
      for (String m : HydraLooks.GLYPH_MODELS[g]) assertTrue(m.startsWith("hydra_"), m);
    }
  }

  @Test
  void hydraModelsLoadWithTheirAnimationsAndTextures() {
    for (String name : hydraModels()) {
      var model = BedrockGeo.model(name);
      var names = new ArrayList<String>();
      model.bones().forEach(b -> names.add(b.name()));
      assertTrue(names.contains("root") && names.contains("chest"), name + ": root e chest");
      assertTrue(names.contains("neck0_0") && names.contains("head0"), name + ": pescoco e cabeca");
      var clips = BedrockAnim.clips(name);
      for (String c : Set.of("idle", "attack", "stunned", "death")) assertTrue(clips.containsKey(c), name + ": clipe " + c);
      assertTrue(model.bodyTopBlocks() > 0.5f, name);
      assertTrue(Files.exists(ASSETS.resolve("textures/entity/geo/" + name + ".png")), name + ": textura");
      assertTrue(Files.exists(ASSETS.resolve("textures/entity/geo/" + name + "_glow.png")), name + ": camada luminosa");
    }
  }

  @Test
  void creatureModelsLoad() {
    for (GeoModels.Def d : GeoModels.CREATURES) {
      var model = BedrockGeo.model(d.name());
      assertFalse(model.bones().isEmpty(), d.name());
      var clips = BedrockAnim.clips(d.name());
      assertTrue(clips.containsKey("idle"), d.name() + ": idle");
      assertTrue(Files.exists(ASSETS.resolve("textures/entity/geo/" + d.name() + ".png")), d.name() + ": textura");
    }
  }

  @Test
  void animationSamplingInterpolates() {
    var t = new BedrockAnim.Track(new float[] {0f, 1f}, new float[][] {{0, 0, 0}, {10, 20, 30}});
    float[] out = new float[3];
    t.sample(0.5f, out);
    assertArrayEquals(new float[] {5, 10, 15}, out, 1e-5f);
    t.sample(2f, out);
    assertArrayEquals(new float[] {10, 20, 30}, out, 1e-5f);
  }

  @Test
  void blockAndItemModelsReferenceExistingTextures() throws Exception {
    List<String> models = new ArrayList<>();
    for (String b : List.of("arcane_altar", "arcane_workbench", "hydra_seal", "mana_crystal", "rune_lamp")) models.add("block/" + b);
    for (String i : List.of("arcane_pen", "creature_pen", "earth_pen", "food_pen", "metal_pen", "phoenix_pen", "potion_pen", "redstone_pen",
        "snow_pen", "stone_pen", "weapon_pen", "wood_pen", "blood_ink", "common_ink", "invisible_ink", "mixed_blood_ink", "mixed_common_ink",
        "mixed_invisible_ink", "permanent_ink")) models.add("item/" + i);
    for (String m : models) {
      var json = com.google.gson.JsonParser.parseString(Files.readString(ASSETS.resolve("models/" + m + ".json"))).getAsJsonObject();
      assertTrue(json.has("elements"), m + ": modelo do Blockbench com elementos");
      for (var e : json.getAsJsonObject("textures").entrySet()) {
        String ref = e.getValue().getAsString();
        assertTrue(ref.startsWith("arcane:"), m + ": textura com namespace " + ref);
        assertTrue(Files.exists(ASSETS.resolve("textures/" + ref.substring(7) + ".png")), m + ": " + ref);
      }
    }
  }

  /**
   * Convencao de rotacao (o erro que fazia o pescoco descer): o Bedrock ja usa os sinais do Java. Com xRot positivo a frente desce,
   * entao no repouso o pescoco da Hidra (que no Blockbench sobe) tem de ter a cabeca ACIMA da base, e as patas abrem para fora.
   */
  @Test
  void hydraNeckRisesAndLegsSplayOutward() {
    for (String name : hydraModels()) {
      var root = BedrockGeo.layer(name).bakeRoot();
      var bones = BedrockGeo.index(name, root);
      // cinematica 2D (y para baixo, z para tras) ao longo do pescoco 0 ate a cabeca
      double y = 0, z = 0, angle = 0;
      double baseY = 0;
      java.util.List<String> chain = new ArrayList<>();
      for (int k = 0; bones.containsKey("neck0_" + k); k++) chain.add("neck0_" + k);
      chain.add("head0");
      boolean first = true;
      for (String c : chain) {
        var pose = bones.get(c).getInitialPose();
        // o offset do filho e relativo ao pai e gira com ele
        double oy = pose.y, oz = pose.z;
        if (first) { y = oy; z = oz; baseY = y; first = false; }
        else {
          double cy = Math.cos(angle), sy = Math.sin(angle);
          y += oy * cy - oz * sy;
          z += oy * sy + oz * cy;
        }
        angle += pose.xRot;
      }
      assertTrue(y < baseY - 8, name + ": a cabeca fica acima da base do pescoco (y Java para baixo: " + y + " vs " + baseY + ")");
      assertTrue(bones.get("neck0_0").getInitialPose().xRot < 0, name + ": a base do pescoco levanta");
      var leg = bones.get("leg0").getInitialPose();
      // pata do lado +x (esquerda do bicho): o pe abre para o lado de dentro de x positivo, ou seja, zRot negativo
      assertEquals(Math.signum(leg.x), -Math.signum(leg.zRot), name + ": a pata abre para fora");
    }
  }
}
