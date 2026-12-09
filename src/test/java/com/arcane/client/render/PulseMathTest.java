package com.arcane.client.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contas puras do pulso de bordas: raio pelo tempo, faixa, rastro, instante de passagem, decaimento das arestas e orcamento. */
class PulseMathTest {
  @Test
  void ringGrowsFromZeroToTheFinalRadiusInAboutOnePointTwoSeconds() {
    assertEquals(1.2f, PulseMath.GROW_TICKS / 20f, 1e-6, "cerca de 1,2 s");
    assertEquals(0f, PulseMath.radiusAt(0f, 20f), 1e-6);
    assertEquals(20f, PulseMath.radiusAt(PulseMath.GROW_TICKS, 20f), 1e-4);
    assertEquals(20f, PulseMath.radiusAt(PulseMath.GROW_TICKS * 3, 20f), 1e-4, "depois de crescer, fica no raio final");
    assertEquals(0f, PulseMath.radiusAt(-5f, 20f), 1e-6, "antes de nascer, zero");
    assertEquals(0f, PulseMath.radiusAt(10f, -3f), 1e-6, "raio negativo vira zero");
    float prev = -1f;
    for (float t = 0f; t <= PulseMath.GROW_TICKS; t += 0.5f) {
      float r = PulseMath.radiusAt(t, 20f);
      assertTrue(r >= prev && r <= 20f + 1e-4, "cresce sem voltar e sem passar do final: " + t + " -> " + r);
      prev = r;
    }
    assertTrue(PulseMath.radiusAt(PulseMath.GROW_TICKS / 2, 20f) > 10f, "sai rapido e chega devagar");
  }

  @Test
  void ringFadesInAboutOnePointFiveSeconds() {
    assertEquals(1.5f, PulseMath.RING_LIFE_TICKS / 20f, 1e-6, "cerca de 1,5 s");
    assertEquals(0f, PulseMath.ringAlpha(-1f), 1e-6, "antes de nascer, nada");
    assertEquals(1f, PulseMath.ringAlpha(0f), 1e-6);
    assertEquals(1f, PulseMath.ringAlpha(PulseMath.RING_FADE_START_TICKS), 1e-6, "cheio ate comecar a apagar");
    assertEquals(0f, PulseMath.ringAlpha(PulseMath.RING_LIFE_TICKS), 1e-6);
    assertEquals(0f, PulseMath.ringAlpha(PulseMath.RING_LIFE_TICKS + 50f), 1e-6);
    float prev = 2f;
    for (float t = 0f; t <= PulseMath.RING_LIFE_TICKS; t += 0.5f) {
      float a = PulseMath.ringAlpha(t);
      assertTrue(a >= 0f && a <= 1f && a <= prev + 1e-6, "so desce: " + t + " -> " + a);
      prev = a;
    }
  }

  @Test
  void bandAndTrailFollowTheRing() {
    assertEquals(1f, PulseMath.bandStrength(12f, 12f, 1f), 1e-6, "forca maxima em cima do anel");
    assertEquals(PulseMath.bandStrength(11f, 12f, 1f), PulseMath.bandStrength(13f, 12f, 1f), 1e-6, "simetrica");
    assertTrue(PulseMath.bandStrength(14f, 12f, 1f) < PulseMath.bandStrength(12.5f, 12f, 1f), "cai com a distancia do anel");
    assertTrue(PulseMath.bandStrength(30f, 12f, 1f) < 1e-6, "longe do anel, nada");
    assertTrue(PulseMath.bandStrength(12f, 12f, 0f) > 0.99f, "largura zero nao divide por zero");
    assertEquals(0f, PulseMath.trailGlow(-0.5f, 4f), 1e-6, "a frente do anel nao tem rastro");
    assertEquals(1f, PulseMath.trailGlow(0f, 4f), 1e-6);
    assertTrue(PulseMath.trailGlow(2f, 4f) > PulseMath.trailGlow(6f, 4f), "decai para tras");
    for (float radius : new float[] {0f, 4f, 16f, 32f, 500f}) {
      float half = PulseMath.bandHalfWidth(radius), trail = PulseMath.trailLength(radius);
      assertTrue(half >= PulseMath.BAND_MIN && half <= PulseMath.BAND_MAX, "faixa limitada: " + half);
      assertTrue(trail >= PulseMath.TRAIL_MIN && trail <= PulseMath.TRAIL_MAX, "rastro limitado: " + trail);
    }
    assertTrue(PulseMath.bandHalfWidth(32f) >= PulseMath.bandHalfWidth(4f), "a faixa cresce com o raio");
  }

  @Test
  void passTickIsTheInverseOfRadiusAt() {
    for (float radius : new float[] {4f, 20f, 32f}) {
      for (float frac = 0f; frac <= 1.0001f; frac += 0.125f) {
        float dist = radius * frac;
        float pass = PulseMath.passTick(dist, radius);
        assertTrue(pass >= 0f && pass <= PulseMath.GROW_TICKS + 1e-4, "dentro do crescimento: " + pass);
        assertEquals(dist, PulseMath.radiusAt(pass, radius), 1e-2 * radius, "o anel chega la no tick certo");
      }
    }
    assertEquals(0f, PulseMath.passTick(0f, 20f), 1e-6, "junto da origem acende na hora");
    assertEquals(PulseMath.GROW_TICKS, PulseMath.passTick(99f, 20f), 1e-4, "alem do raio, acende quando o anel termina");
    assertEquals(0f, PulseMath.passTick(5f, 0f), 1e-6, "raio zero nao quebra");
    float prev = -1f;
    for (float d = 0f; d <= 20f; d += 1f) {
      float pass = PulseMath.passTick(d, 20f);
      assertTrue(pass >= prev, "o que esta mais longe acende depois");
      prev = pass;
    }
  }

  @Test
  void edgesLightWhenTheFrontPassesAndFadeSlowly() {
    float pass = 10f;
    assertEquals(0f, PulseMath.edgeBrightness(pass - 0.01f, pass), 1e-6, "antes da frente passar, apagada");
    assertEquals(1f, PulseMath.edgeBrightness(pass, pass), 1e-6, "acesa na hora");
    assertEquals(0f, PulseMath.edgeBrightness(pass + PulseMath.EDGE_LINGER_TICKS, pass), 1e-6, "apaga de todo no fim");
    assertEquals(0f, PulseMath.edgeBrightness(pass + PulseMath.EDGE_LINGER_TICKS + 30f, pass), 1e-6);
    float prev = 2f;
    for (float t = pass; t < pass + PulseMath.EDGE_LINGER_TICKS; t += 0.5f) {
      float b = PulseMath.edgeBrightness(t, pass);
      assertTrue(b > 0f && b <= prev + 1e-6, "apaga aos poucos, sem voltar: " + b);
      prev = b;
    }
    assertTrue(PulseMath.edgeBrightness(pass + PulseMath.EDGE_LINGER_TICKS / 2, pass) > 0.2f, "ainda se ve na metade do tempo");
  }

  @Test
  void lifeCoversTheRingAndTheLastEdge() {
    assertTrue(PulseMath.lifeTicks() >= PulseMath.RING_LIFE_TICKS);
    assertTrue(PulseMath.lifeTicks() >= PulseMath.GROW_TICKS + PulseMath.EDGE_LINGER_TICKS);
  }

  @Test
  void budgetsAreBoundedByQuality() {
    assertEquals(1500, PulseMath.EDGE_BUDGET, "orcamento provisorio de 1.500 arestas por quadro");
    assertEquals(PulseMath.EDGE_BUDGET, PulseMath.edgeBudget(1.0));
    assertEquals(PulseMath.EDGE_BUDGET, PulseMath.edgeBudget(2.0), "a qualidade nunca passa do orcamento");
    int low = PulseMath.edgeBudget(0.25), mid = PulseMath.edgeBudget(0.6);
    assertTrue(low < mid && mid < PulseMath.EDGE_BUDGET, low + " " + mid);
    for (double q : new double[] {-3.0, 0.0, 0.1, 0.25, 0.5, 1.0, 5.0}) {
      int b = PulseMath.edgeBudget(q);
      assertTrue(b >= Math.round(PulseMath.EDGE_BUDGET * PulseMath.MIN_QUALITY) && b <= PulseMath.EDGE_BUDGET, "qualidade " + q + " deu " + b);
      int s = PulseMath.ringSegments(q);
      assertTrue(s >= PulseMath.RING_MIN_SEGMENTS && s <= PulseMath.RING_MAX_SEGMENTS, "segmentos " + s);
    }
    assertTrue(PulseMath.ringSegments(0.5) < PulseMath.ringSegments(1.5));
  }
}
