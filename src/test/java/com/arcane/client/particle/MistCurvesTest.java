package com.arcane.client.particle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Curvas da nuvem de vapor no {@link ElementFxParticle}: aparece e some devagar, alpha baixo, cresce sem encolher. */
class MistCurvesTest {
  @Test
  void fadeStartsAtZeroPeaksInTheMiddleAndEndsAtZero() {
    assertEquals(0f, ElementFxParticle.mistFade(0f), 1e-6);
    assertEquals(0f, ElementFxParticle.mistFade(1f), 1e-6);
    assertEquals(1f, ElementFxParticle.mistFade(0.4f), 1e-6);
    for (float t = 0f; t <= 1f; t += 0.05f) {
      float a = ElementFxParticle.mistFade(t);
      assertTrue(a >= 0f && a <= 1f);
      assertTrue(a * ElementFxParticle.MIST_ALPHA <= ElementFxParticle.MIST_ALPHA);
    }
    assertTrue(ElementFxParticle.MIST_ALPHA <= 0.4f, "alpha baixo");
  }

  @Test
  void growsMonotonicallyFromSmallToBig() {
    float prev = ElementFxParticle.mistGrowth(0f);
    assertEquals(ElementFxParticle.MIST_GROW_FROM, prev, 1e-6);
    for (float t = 0.05f; t <= 1f; t += 0.05f) {
      float g = ElementFxParticle.mistGrowth(t);
      assertTrue(g >= prev, "nunca encolhe");
      prev = g;
    }
    assertEquals(ElementFxParticle.MIST_GROW_TO, ElementFxParticle.mistGrowth(1f), 1e-6);
  }

  @Test
  void lifeIsLongerThanAnyElementParticle() {
    assertTrue(ElementFxParticle.MIST_MIN_LIFE >= 60, "vida longa");
    assertTrue(ElementFxParticle.MIST_MAX_LIFE > ElementFxParticle.MIST_MIN_LIFE);
  }
}
