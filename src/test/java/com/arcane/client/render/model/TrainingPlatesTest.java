package com.arcane.client.render.model;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static com.arcane.client.render.model.TrainingPlates.Plate.*;
import static org.junit.jupiter.api.Assertions.*;

/** Nivel de armadura do boneco -> placas visiveis (cumulativas) e cor; logica pura, sem renderizar. */
class TrainingPlatesTest {
  @Test
  void platesAreCumulativePerTier() {
    assertEquals(Set.of(), TrainingPlates.platesFor(0));
    assertEquals(EnumSet.of(CHEST), TrainingPlates.platesFor(1));
    assertEquals(EnumSet.of(CHEST, SHOULDERS), TrainingPlates.platesFor(2));
    assertEquals(EnumSet.of(CHEST, SHOULDERS, HELM), TrainingPlates.platesFor(3));
  }

  @Test
  void eachTierKeepsEveryPlateOfTheTierBelow() {
    for (int t = 1; t < TrainingPlates.TIERS; t++) assertTrue(TrainingPlates.platesFor(t).containsAll(TrainingPlates.platesFor(t - 1)));
  }

  @Test
  void outOfRangeTiersWrapLikeTheSignDoes() {
    assertEquals(TrainingPlates.platesFor(3), TrainingPlates.platesFor(-1));
    assertEquals(TrainingPlates.platesFor(0), TrainingPlates.platesFor(4));
    assertEquals(TrainingPlates.platesFor(1), TrainingPlates.platesFor(5));
    assertEquals(TrainingPlates.platesFor(2), TrainingPlates.platesFor(-2));
  }

  @Test
  void plateBonesMatchTheModelBones() {
    for (var plate : TrainingPlates.Plate.values()) assertTrue(TrainingPostModel.BONES.contains(plate.bone()), plate.bone());
    for (String bone : TrainingPostModel.WOOD_BONES) assertTrue(TrainingPostModel.BONES.contains(bone), bone);
    assertEquals(TrainingPostModel.BONES.size(), TrainingPostModel.WOOD_BONES.size() + TrainingPlates.Plate.values().length);
  }

  @Test
  void tintsAreDistinctPerTierAndUntintedAtTierZero() {
    assertEquals(0xFFFFFF, TrainingPlates.tintFor(0));
    assertEquals(0xD8D8D8, TrainingPlates.tintFor(1));
    assertEquals(0x6FE6DD, TrainingPlates.tintFor(2));
    assertEquals(0x4D4248, TrainingPlates.tintFor(3));
    assertNotEquals(TrainingPlates.tintFor(1), TrainingPlates.tintFor(2));
    assertNotEquals(TrainingPlates.tintFor(2), TrainingPlates.tintFor(3));
    assertEquals(0x6F / 255f, TrainingPlates.channel(2, 0), 1e-6);
    assertEquals(0xE6 / 255f, TrainingPlates.channel(2, 1), 1e-6);
    assertEquals(0xDD / 255f, TrainingPlates.channel(2, 2), 1e-6);
  }

  @Test
  void hurtWobbleIsZeroAtRestAndBoundedWhileHit() {
    assertEquals(0f, TrainingPlates.hurtWobble(0, 10));
    assertEquals(0f, TrainingPlates.hurtWobble(5, 0));
    float peak = 0;
    for (int t = 1; t <= 10; t++) {
      float w = TrainingPlates.hurtWobble(t, 10);
      assertTrue(w >= 0f && w <= TrainingPlates.HURT_WOBBLE_DEGREES + 1e-4f);
      peak = Math.max(peak, w);
    }
    assertEquals(TrainingPlates.HURT_WOBBLE_DEGREES, peak, 0.01f);
  }
}
