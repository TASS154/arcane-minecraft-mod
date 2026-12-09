package com.arcane;

import com.arcane.entity.HydraLooks;
import com.arcane.entity.HydraNeck;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Geometria dos pescocos (origem das cabecas, casamento por lado, distancia de caixas) e aparencia da Hidra. */
class HydraNeckTest {

  @Test
  void headsAreBornOnBothSidesAndAtShoulderHeight() {
    for (float yaw : new float[] {0f, 45f, 90f, 135f, 180f, -90f}) {
      Vec3 left = new Vec3(0, 1, 0).cross(Vec3.directionFromRotation(0f, yaw));
      Vec3 first = HydraNeck.rootOffset(0, 9, yaw, 8.0), last = HydraNeck.rootOffset(8, 9, yaw, 8.0);
      assertTrue(first.dot(left) < 0, "a primeira cabeca nasce a direita (yaw " + yaw + ")");
      assertTrue(last.dot(left) > 0, "a ultima nasce a esquerda (yaw " + yaw + ")");
      assertEquals(HydraNeck.sideOf(first, yaw) < 0, first.dot(left) < 0);
      assertEquals(2.5 * 8.0, HydraNeck.rootOffset(2, 9, yaw, 8.0).y, 0.5, "altura do ombro");
      // a frente do corpo: o nascimento fica a frente do centro
      assertTrue(HydraNeck.rootOffset(4, 9, yaw, 8.0).dot(Vec3.directionFromRotation(0f, yaw)) > 0);
    }
  }

  @Test
  void matchBySideKeepsLeftWithLeft() {
    double[] heads = {-3, -1, 1, 3};
    double[] plan = {10, -10, 10, -10}; // alvos misturados: dois a esquerda, dois a direita
    int[] m = HydraNeck.matchBySide(heads, plan);
    assertEquals(-10, plan[m[0]]);
    assertEquals(-10, plan[m[1]]);
    assertEquals(10, plan[m[2]]);
    assertEquals(10, plan[m[3]]);
  }

  @Test
  void boxGapIsZeroWhenTouchingAndMeasuresBoxToBox() {
    AABB a = new AABB(0, 0, 0, 2, 2, 2);
    assertEquals(0.0, HydraNeck.boxGap(a, new AABB(1, 1, 1, 3, 3, 3)), 1e-9);
    assertEquals(3.0, HydraNeck.boxGap(a, new AABB(5, 0, 0, 6, 1, 1)), 1e-9);
    assertEquals(5.0, HydraNeck.boxGap(a, new AABB(5, 6, 0, 6, 7, 1)), 1e-9); // 3 em x, 4 em y
    assertEquals(0.0, HydraNeck.distanceToBox(new Vec3(1, 1, 1), a), 1e-9);
    assertEquals(2.0, HydraNeck.distanceToBox(new Vec3(4, 1, 1), a), 1e-9);
  }

  @Test
  void looksAreDeterministicAndInRange() {
    UUID id = UUID.fromString("6b1c33a1-6f0a-4c39-9c51-1f2d8d4e6a01");
    long seed = HydraLooks.seedOf(id);
    for (int glyph = -1; glyph < 7; glyph++) {
      assertEquals(HydraLooks.paletteIndex(seed, glyph), HydraLooks.paletteIndex(seed, glyph));
      assertTrue(HydraLooks.paletteIndex(seed, glyph) >= 0 && HydraLooks.paletteIndex(seed, glyph) < HydraLooks.PALETTES.length);
      String model = HydraLooks.modelName(seed, glyph);
      assertEquals(model, HydraLooks.modelName(seed, glyph));
      if (glyph < 0) assertTrue(model == null, "sem glifo vale o modelo procedural");
      else assertTrue(java.util.Arrays.asList(HydraLooks.GLYPH_MODELS[glyph]).contains(model), "o modelo e do glifo " + glyph);
    }
    // sementes e glifos diferentes cobrem varias paletas
    java.util.Set<Integer> seen = new java.util.HashSet<>();
    for (int k = 0; k < 200; k++) seen.add(HydraLooks.paletteIndex(HydraLooks.seedOf(new UUID(k * 7919L, k * 104729L)), k % 7));
    assertTrue(seen.size() >= HydraLooks.PALETTES.length - 1, "o sorteio usa as paletas (" + seen + ")");
  }
}
