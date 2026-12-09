package com.arcane.client.render.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** O leitor Bedrock: conversao de espaco (exemplo do poste da analise), espelho de X, hierarquia e recusas da v1. */
class BedrockGeometryTest {
  private static String model(String bones) {
    return model(64, 64, bones);
  }

  private static String model(int w, int h, String bones) {
    return "{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"description\":{\"identifier\":\"geometry.test\","
        + "\"texture_width\":" + w + ",\"texture_height\":" + h + "},\"bones\":[" + bones + "]}]}";
  }

  @Test
  void postExampleGivesTheOffsetAndBoxOfTheAnalysis() {
    // poste: pivo (0,2,0), origem (-2,2,-2), tamanho (4,20,4) -> offset (0,22,0), caixa (-2,-20,-2)
    var g = BedrockGeometry.parse(model("{\"name\":\"post\",\"pivot\":[0,2,0],\"cubes\":[{\"origin\":[-2,2,-2],\"size\":[4,20,4],\"uv\":[40,0]}]}"));
    var post = g.bone("post");
    assertArrayEquals(new float[] {0, 22, 0}, post.offset(), 1e-6f);
    var box = post.boxes().get(0);
    assertArrayEquals(new float[] {-2, -20, -2}, box.min(), 1e-6f);
    assertArrayEquals(new float[] {4, 20, 4}, box.size(), 1e-6f);
    assertEquals(40, box.u());
    assertEquals(0, box.v());
    assertEquals("geometry.test", g.identifier());
    assertEquals(64, g.texW());
    assertEquals(64, g.texH());
  }

  @Test
  void xIsUnmirrored() {
    // o Blockbench exporta X negado: pivo x = -3 vira +3 em Java; origem.x = -(to.x) = -5 com tamanho 2 vira from.x = 3
    var g = BedrockGeometry.parse(model("{\"name\":\"a\",\"pivot\":[-3,0,0],\"cubes\":[{\"origin\":[-5,0,0],\"size\":[2,1,1],\"uv\":[0,0]}]}"));
    assertEquals(3f, g.bone("a").offset()[0], 1e-6f);
    // from.x = -(origin.x + size.x) = 3; relativo ao pivo (3): 0
    assertEquals(0f, g.bone("a").boxes().get(0).min()[0], 1e-6f);
  }

  @Test
  void childOffsetIsRelativeToTheParentPivot() {
    var g = BedrockGeometry.parse(model(
        "{\"name\":\"child\",\"parent\":\"base\",\"pivot\":[-1,5,2],\"cubes\":[]},"
            + "{\"name\":\"base\",\"pivot\":[0,3,0],\"cubes\":[]}"));
    // P = (1,5,2); Q = (0,3,0): (P.x-Q.x, Q.y-P.y, P.z-Q.z) = (1,-2,2); a raiz fica em (0, 24-3, 0)
    assertArrayEquals(new float[] {1, -2, 2}, g.bone("child").offset(), 1e-6f);
    assertArrayEquals(new float[] {0, 21, 0}, g.bone("base").offset(), 1e-6f);
    assertEquals("base", g.bone("child").parent());
    assertNull(g.bone("base").parent());
  }

  @Test
  void rejectsStaticRotationFaceUvAndMissingTexture() {
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(model("{\"name\":\"a\",\"pivot\":[0,0,0],\"rotation\":[0,45,0],\"cubes\":[]}")), "rotacao de osso");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(model(
        "{\"name\":\"a\",\"pivot\":[0,0,0],\"cubes\":[{\"origin\":[0,0,0],\"size\":[1,1,1],\"rotation\":[0,0,10],\"uv\":[0,0]}]}")), "rotacao de cubo");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(model(
        "{\"name\":\"a\",\"pivot\":[0,0,0],\"cubes\":[{\"origin\":[0,0,0],\"size\":[1,1,1],\"uv\":{\"north\":{\"uv\":[0,0],\"uv_size\":[1,1]}}}]}")), "UV por face");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(
        "{\"minecraft:geometry\":[{\"description\":{\"identifier\":\"geometry.x\"},\"bones\":[]}]}"), "falta texture_width");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse("{}"), "falta minecraft:geometry");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse("nao e json {"), "JSON quebrado");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(model("{\"name\":\"a\",\"parent\":\"nada\",\"pivot\":[0,0,0],\"cubes\":[]}")), "pai desconhecido");
    assertThrows(IllegalArgumentException.class, () -> BedrockGeometry.parse(model(
        "{\"name\":\"a\",\"pivot\":[0,0,0],\"cubes\":[{\"origin\":[0,0,0],\"size\":[0,1,1],\"uv\":[0,0]}]}")), "tamanho zero");
  }

  @Test
  void zeroRotationIsAccepted() {
    var g = BedrockGeometry.parse(model("{\"name\":\"a\",\"pivot\":[0,0,0],\"rotation\":[0,0,0],\"cubes\":[{\"origin\":[0,0,0],\"size\":[1,1,1],\"rotation\":[0,0,0],\"uv\":[1,2],\"inflate\":0.25,\"mirror\":true}]}"));
    var box = g.bone("a").boxes().get(0);
    assertEquals(0.25f, box.inflate(), 1e-6f);
    assertTrue(box.mirror());
    assertEquals(1, box.u());
    assertEquals(2, box.v());
  }
}
