package com.arcane.client.render.model;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * O carregador monta a {@code LayerDefinition} do modelo da sombra e ela vira {@code ModelPart} (sem GL, sem Forge rodando).
 * Se a classe de cliente nao carregar no JUnit, este teste falha e a conferencia fica com o {@code runClient}.
 */
class BedrockModelBakeTest {
  @Test
  void loaderBuildsTheShadowLayerFromTheClasspathAndBakesIt() {
    var layer = BedrockModelLoader.load("playful_shadow");
    var root = layer.bakeRoot();
    for (String bone : PlayfulShadowModel.BONES) assertTrue(root.hasChild(bone), "falta o osso " + bone);
    assertEquals(1f, root.getChild("eyes").yScale, 1e-6);
  }

  @Test
  void loaderBuildsTheTrainingPostAndTheTierTogglesThePlates() {
    var root = BedrockModelLoader.load("training_post").bakeRoot();
    for (String bone : TrainingPostModel.BONES) assertTrue(root.hasChild(bone), "falta o osso " + bone);
    var model = new TrainingPostModel(root);
    int[][] shown = {{}, {0}, {0, 1}, {0, 1, 2}};
    var plates = TrainingPlates.Plate.values();
    for (int tier = 0; tier < shown.length; tier++) {
      model.applyTier(tier);
      for (var plate : plates) {
        boolean expected = false;
        for (int i : shown[tier]) if (i == plate.ordinal()) expected = true;
        assertEquals(expected, model.plateVisible(plate), "nivel " + tier + ", placa " + plate);
      }
    }
  }

  @Test
  void loaderTextMatchesTheFileOnDisk() throws IOException {
    String disk = Files.readString(Path.of("src/main/resources/assets/arcane/models/entity/playful_shadow.json"), StandardCharsets.UTF_8);
    assertEquals(disk, BedrockModelLoader.read("playful_shadow"));
    String post = Files.readString(Path.of("src/main/resources/assets/arcane/models/entity/training_post.json"), StandardCharsets.UTF_8);
    assertEquals(post, BedrockModelLoader.read("training_post"));
  }

  @Test
  void missingOrBrokenModelsFailWithTheFileName() {
    var e = assertThrows(IllegalStateException.class, () -> BedrockModelLoader.load("nao_existe"));
    assertTrue(e.getMessage().contains("nao_existe"), e.getMessage());
    var broken = assertThrows(IllegalStateException.class, () -> BedrockModelLoader.build("{}", "quebrado"));
    assertTrue(broken.getMessage().contains("quebrado"), broken.getMessage());
  }
}
