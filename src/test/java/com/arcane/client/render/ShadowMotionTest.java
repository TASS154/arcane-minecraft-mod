package com.arcane.client.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Movimento puro da Sombra Brincalhona: tres fases, escala 0 a 1 a 0, altura do pulo limitada, determinismo. */
class ShadowMotionTest {
  static final int D = 600;

  @Test
  void phasesFollowWindupSustainResolve() {
    assertEquals(ShadowMotion.Phase.WINDUP, ShadowMotion.phase(0f, D));
    assertEquals(ShadowMotion.Phase.WINDUP, ShadowMotion.phase(ShadowMotion.WINDUP_TICKS - 0.5f, D));
    assertEquals(ShadowMotion.Phase.SUSTAIN, ShadowMotion.phase(ShadowMotion.WINDUP_TICKS, D));
    assertEquals(ShadowMotion.Phase.SUSTAIN, ShadowMotion.phase(D / 2f, D));
    assertEquals(ShadowMotion.Phase.RESOLVE, ShadowMotion.phase(D - ShadowMotion.RESOLVE_TICKS, D));
    assertEquals(ShadowMotion.Phase.RESOLVE, ShadowMotion.phase(D - 0.1f, D));
  }

  @Test
  void scaleGoesZeroToOneToZero() {
    assertEquals(0f, ShadowMotion.scale(0f, D), 1e-6);
    assertEquals(1f, ShadowMotion.scale(ShadowMotion.WINDUP_TICKS, D), 1e-6);
    assertEquals(1f, ShadowMotion.scale(D / 2f, D), 1e-6);
    assertEquals(1f, ShadowMotion.scale(D - ShadowMotion.RESOLVE_TICKS, D), 1e-6);
    assertEquals(0f, ShadowMotion.scale(D, D), 1e-6);
    float prev = -1f;
    for (float t = 0; t <= ShadowMotion.WINDUP_TICKS; t += 0.25f) {
      float s = ShadowMotion.scale(t, D);
      assertTrue(s >= prev - 1e-6 && s >= 0f && s <= 1f, "sobe sem voltar: " + s);
      prev = s;
    }
    prev = 2f;
    for (float t = D - ShadowMotion.RESOLVE_TICKS; t <= D; t += 0.25f) {
      float s = ShadowMotion.scale(t, D);
      assertTrue(s <= prev + 1e-6 && s >= 0f && s <= 1f, "desce sem voltar: " + s);
      prev = s;
    }
  }

  @Test
  void hopHeightStaysInRangeAndTouchesTheGround() {
    double max = 0;
    for (float t = 0; t <= D; t += 0.25f) {
      double h = ShadowMotion.hopHeight(t, D);
      assertTrue(h >= 0.0 && h <= ShadowMotion.HOP_HEIGHT + 1e-9, "altura " + h + " em t=" + t);
      max = Math.max(max, h);
    }
    assertTrue(max > ShadowMotion.HOP_HEIGHT * 0.95, "o pulo chega perto do teto: " + max);
    int start = ShadowMotion.windupTicks(D);
    assertEquals(0.0, ShadowMotion.hopHeight(start, D), 1e-9, "comeca no chao, sem salto de altura");
    assertEquals(0.0, ShadowMotion.hopHeight(start + ShadowMotion.HOP_TICKS, D), 1e-9, "pousa a cada 12 ticks");
    assertEquals(0.0, ShadowMotion.hopHeight(2f, D), 1e-9, "sobe do chao sem pular");
    assertEquals(0.0, ShadowMotion.hopHeight(D, D), 1e-9);
  }

  @Test
  void landingFlattensOnTheGroundAndRecoversInTheAir() {
    int start = ShadowMotion.windupTicks(D);
    assertEquals(1f, ShadowMotion.landing(start, D), 1e-6);
    assertEquals(0f, ShadowMotion.landing(start + ShadowMotion.HOP_TICKS / 2f, D), 1e-6);
    assertEquals(ShadowMotion.LAND_SQUASH_Y, ShadowMotion.scaleY(start, D), 1e-5);
    assertEquals(1f, ShadowMotion.scaleY(start + ShadowMotion.HOP_TICKS / 2f, D), 1e-5);
    assertEquals(ShadowMotion.LAND_STRETCH_XZ, ShadowMotion.scaleXZ(start, D), 1e-5);
  }

  @Test
  void resolveFlattensAndSinks() {
    float resolveStart = D - ShadowMotion.RESOLVE_TICKS;
    assertEquals(0.0, ShadowMotion.sink(D / 2f, D), 1e-9);
    assertEquals(0.0, ShadowMotion.sink(resolveStart, D), 1e-9);
    assertEquals(ShadowMotion.SINK_DEPTH, ShadowMotion.sink(D, D), 1e-9);
    assertEquals(ShadowMotion.FLATTEN_Y, ShadowMotion.scaleY(D, D), 1e-5);
    assertEquals(ShadowMotion.FLATTEN_XZ, ShadowMotion.scaleXZ(D, D), 1e-5);
    assertTrue(ShadowMotion.scaleY(D - 2f, D) < ShadowMotion.scaleY(resolveStart, D), "achata aos poucos");
  }

  @Test
  void shortDurationsDoNotOverlapPhases() {
    for (int d = 1; d <= 40; d++) {
      assertTrue(ShadowMotion.windupTicks(d) + ShadowMotion.resolveTicks(d) <= d, "duracao " + d);
      for (float t = 0; t <= d; t += 0.5f) {
        float s = ShadowMotion.scale(t, d);
        assertTrue(s >= 0f && s <= 1f, "escala " + s + " duracao " + d + " t " + t);
      }
    }
  }

  @Test
  void orbitStaysAtTheRadiusAndIsDeterministic() {
    for (float t = 0; t < 100; t += 3.3f) {
      double[] o = ShadowMotion.orbitOffset(t, 1.0);
      assertEquals(ShadowMotion.ORBIT_RADIUS, Math.hypot(o[0], o[1]), 1e-9);
      assertArrayEquals(o, ShadowMotion.orbitOffset(t, 1.0));
    }
    assertNotEquals(ShadowMotion.orbitOffset(5f, 0.0)[0], ShadowMotion.orbitOffset(5f, 2.0)[0], "a fase inicial muda a posicao");
  }

  @Test
  void lookAndBlinkAndSwayStayBounded() {
    boolean looksAtTarget = false, looksAway = false, blinks = false, open = false;
    for (float t = 0; t < 300; t += 0.5f) {
      float w = ShadowMotion.lookTargetWeight(t);
      assertTrue(w >= 0f && w <= 1f);
      looksAtTarget |= w == 1f;
      looksAway |= w == 0f;
      float b = ShadowMotion.blink(t);
      assertTrue(b >= ShadowMotion.BLINK_MIN - 1e-6 && b <= 1f);
      blinks |= b < 0.2f;
      open |= b == 1f;
      assertTrue(Math.abs(ShadowMotion.earSway(t, true)) <= ShadowMotion.EAR_SWAY + 1e-6);
      assertTrue(Math.abs(ShadowMotion.earSway(t, false)) <= ShadowMotion.EAR_SWAY + 1e-6);
      assertTrue(Math.abs(ShadowMotion.tailSway(t)) <= ShadowMotion.TAIL_SWAY + 1e-6);
      float yaw = ShadowMotion.yawDegrees(t, 0.5);
      assertTrue(Float.isFinite(yaw));
    }
    assertTrue(looksAtTarget && looksAway, "olha para o alvo de vez em quando");
    assertTrue(blinks && open, "pisca de vez em quando");
  }

  @Test
  void yawFacesTheTargetWhenLookingAtIt() {
    // t = 10: dentro da janela de olhar (6 a 18); a sombra esta em (cos a, sin a) e o alvo na direcao oposta
    float t = 10f;
    double a = ShadowMotion.orbitAngle(t, 0.0);
    float expected = ShadowMotion.yawOf(-Math.cos(a), -Math.sin(a));
    assertEquals(0f, ShadowMotion.wrapDegrees(ShadowMotion.yawDegrees(t, 0.0) - expected), 1e-3);
  }
}
