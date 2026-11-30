package com.arcane.ambient;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Regras puras dos fragmentos de cristal (QA rodada 5, item 5): contador, limiares, taxas e sorteio. */
class CrystalExposureTest {

  @Test
  void counterRisesOneSecondPerSecondWhileExposed() {
    assertEquals(1.0, CrystalExposure.step(0.0, true, 1.0, 4.0), 1e-9);
    assertEquals(601.0, CrystalExposure.step(600.0, true, 1.0, 4.0), 1e-9);
  }

  @Test
  void counterFallsFourTimesFasterAndNeverGoesNegative() {
    // 10 min de exposicao (600 s) descem a zero em ~2,5 min (150 s): 4 s por segundo.
    double seconds = 600.0;
    for (int i = 0; i < 75; i++) seconds = CrystalExposure.step(seconds, false, 1.0, 4.0);
    assertEquals(300.0, seconds, 1e-9, "75 s sem fragmento descem 300 s");
    for (int i = 0; i < 75; i++) seconds = CrystalExposure.step(seconds, false, 1.0, 4.0);
    assertEquals(0.0, seconds, 1e-9, "em 150 s chega a zero");
    assertEquals(0.0, CrystalExposure.step(seconds, false, 1.0, 4.0), 1e-9, "nunca fica negativo");
  }

  @Test
  void counterDoesNotResetWhenFragmentLeavesOrPlayerMoves() {
    // Uma unica pausa sem fragmento so desce o ritmo de descida: nao zera.
    assertEquals(96.0, CrystalExposure.step(100.0, false, 1.0, 4.0), 1e-9);
  }

  @Test
  void weaknessStartsAtItsThreshold() {
    assertFalse(CrystalExposure.weaknessDue(299.0, 300));
    assertTrue(CrystalExposure.weaknessDue(300.0, 300));
  }

  @Test
  void poisonZoneStartsAtFifteenMinutesAndRisesEveryTenMinutes() {
    assertEquals(0, CrystalExposure.poisonZone(899.0, 900, 600));
    assertEquals(1, CrystalExposure.poisonZone(900.0, 900, 600), "zona 1 aos 15 min");
    assertEquals(1, CrystalExposure.poisonZone(1499.0, 900, 600));
    assertEquals(2, CrystalExposure.poisonZone(1500.0, 900, 600), "zona 2 dez minutos depois");
    assertEquals(3, CrystalExposure.poisonZone(2100.0, 900, 600));
    assertEquals(4, CrystalExposure.poisonZone(2700.0, 900, 600));
    assertEquals(5, CrystalExposure.poisonZone(3300.0, 900, 600));
    assertEquals(5, CrystalExposure.poisonZone(100000.0, 900, 600), "teto na zona 5");
  }

  @Test
  void poisonRateIsZeroBeforeZoneOneAndOnlyConfusesAtZoneOne() {
    assertEquals(0.0, CrystalExposure.poisonRate(0), 1e-9);
    // Zona 1 fica no limiar de dano (0,2 nao passa de 0,2): so confunde.
    assertEquals(0.2, CrystalExposure.poisonRate(1), 1e-9);
    assertEquals(0.3, CrystalExposure.poisonRate(2), 1e-9);
    assertEquals(0.6, CrystalExposure.poisonRate(5), 1e-9);
  }

  @Test
  void fragmentBoostPrefersCarryingThenNearThenNothing() {
    assertEquals(2.0, CrystalExposure.boost(true, false, 2.0, 1.5), 1e-9, "no inventario x2");
    assertEquals(2.0, CrystalExposure.boost(true, true, 2.0, 1.5), 1e-9, "no inventario vence o perto");
    assertEquals(1.5, CrystalExposure.boost(false, true, 2.0, 1.5), 1e-9, "perto x1,5");
    assertEquals(1.0, CrystalExposure.boost(false, false, 2.0, 1.5), 1e-9, "sem fragmento");
  }

  @Test
  void dropRollUsesStrictLessThanChance() {
    assertTrue(CrystalExposure.dropsFragment(0.19, 0.2));
    assertFalse(CrystalExposure.dropsFragment(0.2, 0.2));
    assertFalse(CrystalExposure.dropsFragment(0.0, 0.0), "chance 0 nunca solta");
    assertTrue(CrystalExposure.dropsFragment(0.999, 1.0), "chance 1 sempre solta");
  }

  @Test
  void tenMinutesExposedThenRecoveryFollowsTheSchedule() {
    // Ritmo da QA: 15 min com fragmento chegam a zona 1 e a Fraqueza ja passou (5 min).
    double seconds = 0.0;
    for (int i = 0; i < 900; i++) seconds = CrystalExposure.step(seconds, true, 1.0, 4.0);
    assertTrue(CrystalExposure.weaknessDue(seconds, 300));
    assertEquals(1, CrystalExposure.poisonZone(seconds, 900, 600));
    // Largar o fragmento: 900 s descem em 225 s; enquanto isso a zona cai.
    for (int i = 0; i < 225; i++) seconds = CrystalExposure.step(seconds, false, 1.0, 4.0);
    assertEquals(0.0, seconds, 1e-9);
    assertEquals(0, CrystalExposure.poisonZone(seconds, 900, 600), "descer ate zero tira o envenenamento");
  }
}
