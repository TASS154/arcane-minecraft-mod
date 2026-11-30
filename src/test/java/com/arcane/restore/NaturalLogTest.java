package com.arcane.restore;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NaturalLogTest {
  @Test
  void samePositionOnlyRefreshesTheTick() {
    var log = new NaturalLog();
    log.add(42L, 10);
    log.add(42L, 500);
    assertEquals(1, log.size(), "a mesma posicao nao ocupa duas vezes");
    assertEquals(500L, log.raw().get(42L));
  }

  @Test
  void noCapOnHowManyPositionsItKeeps() {
    var log = new NaturalLog();
    for (long i = 0; i < 20_000; i++) log.add(i, 1);
    assertEquals(20_000, log.size(), "sem teto de quantidade (uma cratera grande passa de 4.096)");
  }

  @Test
  void trimDropsOnlyWhatPassedTheWindow() {
    var log = new NaturalLog();
    log.add(1L, 0);
    log.add(2L, 2000);
    log.trim(2300, 2400);
    assertEquals(2, log.size(), "a janela de 2400 ticks ainda cobre as duas");
    log.trim(2500, 1000);
    assertEquals(1, log.size(), "a primeira passou da janela");
    assertEquals(2L, log.raw().keySet().iterator().nextLong());
  }

  @Test
  void roundTripKeepsPositionsAndTicks() {
    var log = new NaturalLog();
    log.add(7L, 11);
    log.add(-9L, 22);
    var copy = new NaturalLog();
    copy.load(log.toArray());
    assertEquals(2, copy.size());
    assertEquals(11L, copy.raw().get(7L));
    assertEquals(22L, copy.raw().get(-9L));
    assertEquals(4, copy.toArray().length, "posicao e tick de cada entrada, em pares");
  }
}
