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
  void loaderTextMatchesTheFileOnDisk() throws IOException {
    String disk = Files.readString(Path.of("src/main/resources/assets/arcane/models/entity/playful_shadow.json"), StandardCharsets.UTF_8);
    assertEquals(disk, BedrockModelLoader.read("playful_shadow"));
  }

  @Test
  void missingOrBrokenModelsFailWithTheFileName() {
    var e = assertThrows(IllegalStateException.class, () -> BedrockModelLoader.load("nao_existe"));
    assertTrue(e.getMessage().contains("nao_existe"), e.getMessage());
    var broken = assertThrows(IllegalStateException.class, () -> BedrockModelLoader.build("{}", "quebrado"));
    assertTrue(broken.getMessage().contains("quebrado"), broken.getMessage());
  }
}
