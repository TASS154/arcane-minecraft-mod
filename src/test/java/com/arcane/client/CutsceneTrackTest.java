package com.arcane.client;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Interpolacao dos quadros-chave da cutscene e as regras de cancelamento (funcoes puras). */
class CutsceneTrackTest {
  private static final List<CutsceneTrack.Key> TWO = List.of(
      new CutsceneTrack.Key(0f, 0f, 1.0f, 0f),
      new CutsceneTrack.Key(1f, 1f, 0.8f, 1f));

  @Test
  void endpointsAndMidpointAreExact() {
    var a = CutsceneTrack.sample(TWO, 0f);
    assertEquals(0f, a.bars(), 1e-6);
    assertEquals(1.0f, a.fov(), 1e-6);
    var b = CutsceneTrack.sample(TWO, 1f);
    assertEquals(1f, b.bars(), 1e-6);
    assertEquals(0.8f, b.fov(), 1e-6);
    assertEquals(1f, b.flash(), 1e-6);
    var mid = CutsceneTrack.sample(TWO, 0.5f);
    assertEquals(0.5f, mid.bars(), 1e-6, "a curva suave passa pelo meio no meio");
    assertEquals(0.9f, mid.fov(), 1e-6);
  }

  @Test
  void interpolationIsSmoothNotLinearAndMonotonic() {
    float quarter = CutsceneTrack.sample(TWO, 0.25f).bars();
    assertTrue(quarter < 0.25f && quarter > 0f, "a curva suave sai devagar (menos que o linear): " + quarter);
    float prev = -1f;
    for (float p = 0f; p <= 1.0001f; p += 0.01f) {
      float v = CutsceneTrack.sample(TWO, p).bars();
      assertTrue(v >= prev - 1e-6f, "so sobe: " + p + " -> " + v);
      prev = v;
    }
  }

  @Test
  void outsideTheTrackHoldsTheEndKeys() {
    assertEquals(CutsceneTrack.sample(TWO, 0f), CutsceneTrack.sample(TWO, -3f), "antes do inicio vale o primeiro quadro");
    assertEquals(CutsceneTrack.sample(TWO, 1f), CutsceneTrack.sample(TWO, 7f), "depois do fim vale o ultimo");
    var late = List.of(new CutsceneTrack.Key(0.5f, 1f, 0.9f, 0f), new CutsceneTrack.Key(1f, 0f, 1f, 0f));
    assertEquals(1f, CutsceneTrack.sample(late, 0f).bars(), 1e-6, "antes do primeiro quadro, segura o primeiro");
    assertEquals(0.9f, CutsceneTrack.sample(late, 0.2f).fov(), 1e-6);
  }

  @Test
  void emptyTrackMeansNoCutscene() {
    var s = CutsceneTrack.sample(List.of(), 0.5f);
    assertEquals(new CutsceneTrack.Sample(0f, 1f, 0f), s);
  }

  @Test
  void singleKeyAndStackedKeysDoNotDivideByZero() {
    var one = CutsceneTrack.sample(List.of(new CutsceneTrack.Key(0.5f, 1f, 0.9f, 0f)), 0.7f);
    assertEquals(1f, one.bars(), 1e-6);
    var stacked = List.of(new CutsceneTrack.Key(0f, 0f, 1f, 0f), new CutsceneTrack.Key(0.5f, 1f, 0.9f, 0f), new CutsceneTrack.Key(0.5f, 0.2f, 1.1f, 0f), new CutsceneTrack.Key(1f, 0f, 1f, 0f));
    for (float p = 0f; p <= 1f; p += 0.05f) {
      var s = CutsceneTrack.sample(stacked, p);
      assertFalse(Float.isNaN(s.bars()) || Float.isNaN(s.fov()) || Float.isNaN(s.flash()), "sem NaN em " + p);
    }
  }

  @Test
  void absurdKeyValuesAreClamped() {
    var wild = List.of(new CutsceneTrack.Key(0f, 5f, 9f, -3f), new CutsceneTrack.Key(1f, -5f, 0.01f, 9f));
    for (float p : new float[] {0f, 0.3f, 1f}) {
      var s = CutsceneTrack.sample(wild, p);
      assertTrue(s.bars() >= 0f && s.bars() <= 1f, "faixas de 0 a 1: " + s.bars());
      assertTrue(s.fov() >= CutsceneTrack.FOV_MIN_SCALE && s.fov() <= CutsceneTrack.FOV_MAX_SCALE, "FOV limitado: " + s.fov());
      assertTrue(s.flash() >= 0f && s.flash() <= 1f, "clarao de 0 a 1: " + s.flash());
    }
  }

  @Test
  void defaultTrackIsOrderedStartsAndEndsClosedAndHasAFlash() {
    var keys = CutsceneTrack.DEFAULT;
    float prev = -1f;
    for (var k : keys) {
      assertTrue(k.at() >= prev, "quadros em ordem crescente");
      prev = k.at();
    }
    assertEquals(0f, keys.get(0).at(), 1e-6);
    assertEquals(1f, keys.get(keys.size() - 1).at(), 1e-6);
    assertEquals(new CutsceneTrack.Sample(0f, 1f, 0f), CutsceneTrack.sample(keys, 0f), "comeca sem faixas e com o FOV normal");
    assertEquals(new CutsceneTrack.Sample(0f, 1f, 0f), CutsceneTrack.sample(keys, 1f), "termina sem faixas e com o FOV normal");
    float maxFlash = 0f, maxBars = 0f;
    for (float p = 0f; p <= 1f; p += 0.01f) {
      maxFlash = Math.max(maxFlash, CutsceneTrack.sample(keys, p).flash());
      maxBars = Math.max(maxBars, CutsceneTrack.sample(keys, p).bars());
    }
    assertEquals(1f, maxBars, 1e-6, "as faixas chegam a abrir por inteiro");
    assertTrue(maxFlash > 0.9f, "ha um clarao de entrada");
  }

  @Test
  void reduceFlashesRemovesTheFlashAndKeepsTheFraming() {
    for (float p = 0f; p <= 1f; p += 0.01f) {
      var calm = CutsceneTrack.sampleDefault(p, true);
      var full = CutsceneTrack.sampleDefault(p, false);
      assertEquals(0f, calm.flash(), 1e-6, "sem clarao com reduzir clarões em " + p);
      assertEquals(full.bars(), calm.bars(), 1e-6);
      assertEquals(full.fov(), calm.fov(), 1e-6);
    }
    assertTrue(CutsceneTrack.sampleDefault(0.12f, false).flash() > 0.9f, "sem a opcao, o clarao existe");
  }

  @Test
  void progressAndDurationHelpers() {
    assertEquals(0f, CutsceneTrack.progress(0, 0f, 50), 1e-6);
    assertEquals(0.5f, CutsceneTrack.progress(24, 1f, 50), 1e-6, "tick mais a fracao do tick");
    assertEquals(1f, CutsceneTrack.progress(80, 0.5f, 50), 1e-6, "limitado a 1");
    assertEquals(1f, CutsceneTrack.progress(3, 0f, 0), 1e-6, "duracao zero ja acabou");
    assertEquals(1, CutsceneTrack.clampTicks(-4, 50));
    assertEquals(50, CutsceneTrack.clampTicks(9999, 50));
    assertEquals(30, CutsceneTrack.clampTicks(30, 50));
    assertEquals(50f / 20f, 2.5f, "50 ticks sao 2,5 s");
  }

  @Test
  void cancelByANewMovementKeyOrByDamage() {
    int forward = 1, back = 2, jump = 1 << 4;
    assertFalse(CutsceneTrack.newKeyPressed(0, 0), "nada apertado: nao cancela");
    assertFalse(CutsceneTrack.newKeyPressed(forward, forward), "quem ja vinha andando nao cancela por isso");
    assertTrue(CutsceneTrack.newKeyPressed(forward | back, forward), "outra tecla apertada cancela");
    assertTrue(CutsceneTrack.newKeyPressed(jump, 0), "qualquer tecla de movimento cancela");
    int held = CutsceneTrack.stillHeld(0, forward);
    assertEquals(0, held, "soltou: sai da mascara");
    assertTrue(CutsceneTrack.newKeyPressed(forward, held), "soltar e apertar de novo cancela");
    assertEquals(forward, CutsceneTrack.stillHeld(forward | back, forward), "so continua o que ja estava apertado");
    assertTrue(CutsceneTrack.tookDamage(20f, 18f), "perder vida e dano");
    assertFalse(CutsceneTrack.tookDamage(18f, 20f), "curar nao cancela");
    assertFalse(CutsceneTrack.tookDamage(20f, 20f), "mesma vida nao cancela");
  }
}
