package com.arcane.client.render.model;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Os modelos de entidade do Blockbench (Bedrock) em {@code assets/arcane/models/entity}: existem, sao validos, tem os ossos
 * esperados, as caixas de UV cabem no canvas e nao se sobrepoem, e a textura PNG tem o tamanho do JSON.
 */
class EntityModelAssetsTest {
  static final Path MODELS = Path.of("src/main/resources/assets/arcane/models/entity");
  static final Path TEXTURES = Path.of("src/main/resources/assets/arcane/textures/entity");

  static BedrockGeometry.Geometry load(String id) throws IOException {
    Path file = MODELS.resolve(id + ".json");
    assertTrue(Files.isRegularFile(file), "falta o modelo " + file);
    String json = Files.readString(file, StandardCharsets.UTF_8);
    assertTrue(JsonParser.parseString(json).isJsonObject(), "JSON invalido");
    assertEquals(1, JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("minecraft:geometry").size(), "uma geometria so");
    return BedrockGeometry.parse(json);
  }

  /** Cada caixa de UV (u, v, largura 2(d+w), altura d+h) cabe no canvas e nao cobre outra. */
  static void assertUvBoxesFit(BedrockGeometry.Geometry g) {
    List<int[]> rects = new ArrayList<>();
    List<String> names = new ArrayList<>();
    for (var bone : g.bones()) {
      for (int i = 0; i < bone.boxes().size(); i++) {
        var box = bone.boxes().get(i);
        float w = box.size()[0], h = box.size()[1], d = box.size()[2];
        assertTrue(w > 0 && h > 0 && d > 0, bone.name() + ": tamanho > 0");
        int rw = (int) Math.ceil(2 * (d + w)), rh = (int) Math.ceil(d + h);
        assertTrue(box.u() >= 0 && box.v() >= 0, bone.name() + ": UV negativo");
        assertTrue(box.u() + rw <= g.texW(), bone.name() + ": passa da largura do canvas (" + (box.u() + rw) + " > " + g.texW() + ")");
        assertTrue(box.v() + rh <= g.texH(), bone.name() + ": passa da altura do canvas (" + (box.v() + rh) + " > " + g.texH() + ")");
        rects.add(new int[] {box.u(), box.v(), box.u() + rw, box.v() + rh});
        names.add(bone.name() + "#" + i);
      }
    }
    for (int a = 0; a < rects.size(); a++) {
      for (int b = a + 1; b < rects.size(); b++) {
        int[] p = rects.get(a), q = rects.get(b);
        boolean overlap = p[0] < q[2] && q[0] < p[2] && p[1] < q[3] && q[1] < p[3];
        // o layout de caixa tem cantos vazios; o teste e conservador e so olha os retangulos inteiros
        assertFalse(overlap, "as caixas de UV " + names.get(a) + " e " + names.get(b) + " se sobrepoem");
      }
    }
  }

  @Test
  void playfulShadowModelIsValidWithTheExpectedBonesAndCubes() throws IOException {
    var g = load("playful_shadow");
    assertEquals("geometry.playful_shadow", g.identifier());
    assertEquals(32, g.texW());
    assertEquals(32, g.texH());
    assertEquals(Set.copyOf(PlayfulShadowModel.BONES), Set.copyOf(g.bones().stream().map(BedrockGeometry.Bone::name).toList()), "ossos");
    assertEquals(PlayfulShadowModel.BONES.size(), g.bones().size(), "sem osso repetido");
    for (var bone : g.bones()) assertNull(bone.parent(), bone.name() + ": todos os ossos na raiz");
    assertUvBoxesFit(g);

    // a tabela da analise: osso, cubo, from, to, UV (em coordenadas do Blockbench, que sao as de Java em X)
    Object[][] expected = {
        {"body", new float[] {0, 1, 0}, new float[] {-3, 1, -3}, new float[] {3, 6, 3}, 0, 0},
        {"body", new float[] {0, 1, 0}, new float[] {-2, 6, -2}, new float[] {2, 8, 2}, 0, 12},
        {"eyes", new float[] {0, 4, -3}, new float[] {1, 3, -3.5f}, new float[] {2, 5, -2.5f}, 16, 12},
        {"eyes", new float[] {0, 4, -3}, new float[] {-2, 3, -3.5f}, new float[] {-1, 5, -2.5f}, 20, 12},
        {"ear_left", new float[] {2, 7, 0}, new float[] {1, 7, -1}, new float[] {3, 10, 0}, 0, 18},
        {"ear_right", new float[] {-2, 7, 0}, new float[] {-3, 7, -1}, new float[] {-1, 9, 0}, 6, 18},
        {"foot_left", new float[] {2, 1, 0}, new float[] {1, 0, -2}, new float[] {3, 1, 1}, 12, 18},
        {"foot_right", new float[] {-2, 1, 0}, new float[] {-3, 0, -2}, new float[] {-1, 1, 1}, 12, 22},
        {"tail", new float[] {0, 3, 3}, new float[] {-1, 2, 3}, new float[] {1, 4, 6}, 0, 22},
    };
    int[] perBone = new int[expected.length];
    for (Object[] e : expected) {
      var bone = g.bone((String) e[0]);
      assertNotNull(bone, (String) e[0]);
      float[] pivot = (float[]) e[1], from = (float[]) e[2], to = (float[]) e[3];
      assertArrayEquals(new float[] {pivot[0], 24 - pivot[1], pivot[2]}, bone.offset(), 1e-4f, e[0] + ": offset");
      boolean found = false;
      for (var box : bone.boxes()) {
        float[] min = {from[0] - pivot[0], pivot[1] - to[1], from[2] - pivot[2]};
        float[] size = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        if (box.u() == (int) e[4] && box.v() == (int) e[5] && close(box.min(), min) && close(box.size(), size)) found = true;
      }
      assertTrue(found, "falta o cubo de " + e[0] + " em " + java.util.Arrays.toString(from) + " ate " + java.util.Arrays.toString(to));
    }
    int cubes = g.bones().stream().mapToInt(b -> b.boxes().size()).sum();
    assertEquals(expected.length, cubes, "numero de cubos");
  }

  private static boolean close(float[] a, float[] b) {
    for (int i = 0; i < 3; i++) if (Math.abs(a[i] - b[i]) > 1e-4f) return false;
    return true;
  }

  @Test
  void playfulShadowTextureMatchesTheModelCanvas() throws IOException {
    var g = load("playful_shadow");
    Path png = TEXTURES.resolve("playful_shadow.png");
    assertTrue(Files.isRegularFile(png), "falta a textura " + png);
    BufferedImage img = ImageIO.read(png.toFile());
    assertNotNull(img, "PNG ilegivel");
    assertEquals(g.texW(), img.getWidth());
    assertEquals(g.texH(), img.getHeight());
    // todo pixel de uma face de caixa e opaco (a textura e gerada a partir do mesmo JSON)
    for (var bone : g.bones()) {
      for (var box : bone.boxes()) {
        int w = Math.round(box.size()[0]), h = Math.round(box.size()[1]), d = Math.round(box.size()[2]);
        int a = img.getRGB(box.u() + d + w / 2, box.v() + d + h / 2) >>> 24; // meio da face da frente
        assertEquals(255, a, bone.name() + ": a face da frente nao foi pintada");
      }
    }
  }
}
