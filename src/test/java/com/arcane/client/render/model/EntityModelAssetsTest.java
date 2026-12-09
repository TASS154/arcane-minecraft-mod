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

  // --- training_post (boneco de treino): poste, barra, cabeca e tres placas por nivel de armadura ---

  @Test
  void trainingPostModelIsValidWithTheExpectedBonesAndCubes() throws IOException {
    var g = load("training_post");
    assertEquals("geometry.training_post", g.identifier());
    assertEquals(64, g.texW());
    assertEquals(64, g.texH());
    assertEquals(Set.copyOf(TrainingPostModel.BONES), Set.copyOf(g.bones().stream().map(BedrockGeometry.Bone::name).toList()), "ossos");
    assertEquals(TrainingPostModel.BONES.size(), g.bones().size(), "sem osso repetido");
    for (var bone : g.bones()) assertNull(bone.parent(), bone.name() + ": todos os ossos na raiz");
    assertUvBoxesFit(g);

    // osso, pivo, from, to (Blockbench), UV. A faixa Z da cabeca (head_round_z) tem 23,5..27,5 em Y (e nao 23..28 da analise)
    // para nao brigar de profundidade (z-fighting) com o topo e o fundo da faixa X, que ocupa a mesma area.
    Object[][] expected = {
        {"base", new float[] {0, 0, 0}, new float[] {-5, 0, -5}, new float[] {5, 2, 5}, 0, 0},
        {"post", new float[] {0, 2, 0}, new float[] {-2, 2, -2}, new float[] {2, 22, 2}, 40, 0},
        {"crossbar", new float[] {0, 18.5f, 0}, new float[] {-8, 17, -1.5f}, new float[] {8, 20, 1.5f}, 0, 12},
        {"head", new float[] {0, 22, 0}, new float[] {-4, 22, -4}, new float[] {4, 29, 4}, 0, 18},
        {"head", new float[] {0, 22, 0}, new float[] {-3, 29, -3}, new float[] {3, 30, 3}, 32, 24},
        {"head", new float[] {0, 22, 0}, new float[] {-5, 23, -3}, new float[] {5, 28, 3}, 0, 33},
        {"head", new float[] {0, 22, 0}, new float[] {-3, 23.5f, -5}, new float[] {3, 27.5f, 5}, 0, 44},
        {"plate_chest", new float[] {0, 13, -2}, new float[] {-3, 10, -3}, new float[] {3, 16, -2}, 32, 33},
        {"plate_shoulders", new float[] {0, 18.5f, 0}, new float[] {-8, 16, -2.5f}, new float[] {-4, 21, 2.5f}, 46, 33},
        {"plate_shoulders", new float[] {0, 18.5f, 0}, new float[] {4, 16, -2.5f}, new float[] {8, 21, 2.5f}, 46, 43},
        {"plate_helm", new float[] {0, 26, -5}, new float[] {-4, 25, -6}, new float[] {4, 27, -5}, 32, 59},
    };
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
    assertEquals(expected.length, g.bones().stream().mapToInt(b -> b.boxes().size()).sum(), "numero de cubos");

    // cabe na hitbox (1,95 bloco = 31,2 px) e e um objeto, nao uma figura humana: mais largo (barra de 16 px) que a hitbox (9,6 px)
    float top = 0, widest = 0;
    for (var bone : g.bones()) {
      for (var box : bone.boxes()) {
        float yTop = 24 - bone.offset()[1] - box.min()[1];
        top = Math.max(top, yTop);
        widest = Math.max(widest, box.size()[0]);
      }
    }
    assertTrue(top <= 31f, "altura " + top + " px passa da hitbox de 1,95 bloco");
    assertEquals(30f, top, 1e-4f, "a cabeca fecha em 30 px");
    assertTrue(widest >= 16f, "a barra transversal deve ser a peca mais larga");
  }

  @Test
  void trainingPostTextureMatchesTheModelCanvasAndThePlatesAreNeutralGray() throws IOException {
    var g = load("training_post");
    Path png = TEXTURES.resolve("training_post.png");
    assertTrue(Files.isRegularFile(png), "falta a textura " + png);
    BufferedImage img = ImageIO.read(png.toFile());
    assertNotNull(img, "PNG ilegivel");
    assertEquals(g.texW(), img.getWidth());
    assertEquals(g.texH(), img.getHeight());
    for (var bone : g.bones()) {
      boolean plate = bone.name().startsWith("plate_");
      for (var box : bone.boxes()) {
        int w = Math.round(box.size()[0]), h = Math.round(box.size()[1]), d = Math.round(box.size()[2]);
        assertEquals(255, img.getRGB(box.u() + d + w / 2, box.v() + d + h / 2) >>> 24, bone.name() + ": a face da frente nao foi pintada");
        if (!plate) continue;
        // a cor do nivel multiplica a textura: a placa precisa ser cinza neutro e claro, senao a tinta sai errada
        for (int x = box.u() + d; x < box.u() + d + w; x++) {
          for (int y = box.v() + d; y < box.v() + d + h; y++) {
            int rgb = img.getRGB(x, y);
            int r = (rgb >> 16) & 0xFF, gg = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
            assertTrue(Math.abs(r - gg) <= 12 && Math.abs(gg - b) <= 12, bone.name() + ": placa nao neutra em " + x + "," + y);
            assertTrue(r >= 120, bone.name() + ": placa escura demais para receber tinta em " + x + "," + y);
          }
        }
      }
    }
  }
}
