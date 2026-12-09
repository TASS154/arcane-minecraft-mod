package com.arcane.client.render;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Geometria pura da nuvem de chuva: contagens limitadas pela qualidade, determinismo pela semente e curvas das fases. */
class RainCloudShapeTest {
  @Test
  void puffCountGrowsWithQualityButStaysInsideTheBounds() {
    int sparse = RainCloudShape.puffCount(5, 0.25), normal = RainCloudShape.puffCount(5, 1.0), dense = RainCloudShape.puffCount(5, 2.0);
    assertTrue(sparse <= normal && normal <= dense, sparse + " " + normal + " " + dense);
    assertTrue(sparse < dense, "a qualidade muda o numero de puffs");
    for (double radius : new double[] {0.0, 1.0, 5.0, 24.0, 500.0}) {
      for (double q : new double[] {-1.0, 0.0, 0.25, 1.0, 2.0, 50.0}) {
        int n = RainCloudShape.puffCount(radius, q);
        assertTrue(n >= RainCloudShape.MIN_PUFFS && n <= RainCloudShape.MAX_PUFFS, "raio " + radius + " qualidade " + q + " deu " + n);
      }
    }
    assertEquals(RainCloudShape.MAX_PUFFS, RainCloudShape.puffCount(500, 2.0), "raio enorme bate no teto");
  }

  @Test
  void dropsPerTickIsLimitedByQualityBudgetAndHardCap() {
    int sparse = RainCloudShape.dropsPerTick(5, 0.25, 400), normal = RainCloudShape.dropsPerTick(5, 1.0, 400), dense = RainCloudShape.dropsPerTick(5, 2.0, 400);
    assertTrue(sparse < normal && normal <= dense, sparse + " " + normal + " " + dense);
    for (double q : new double[] {0.25, 1.0, 2.0}) {
      for (int budget : new int[] {0, 8, 80, 400, 100000}) {
        int n = RainCloudShape.dropsPerTick(5, q, budget);
        assertTrue(n >= 1, "sempre ao menos 1 risco");
        assertTrue(n <= RainCloudShape.MAX_DROPS_PER_TICK, "teto duro: " + n);
        assertTrue(n <= Math.max(1, budget / RainCloudShape.DROP_BUDGET_DIVISOR), "orcamento de FxSettings: " + n + " com " + budget);
      }
    }
    assertEquals(RainCloudShape.MAX_DROPS_PER_TICK, RainCloudShape.dropsPerTick(24, 2.0, 100000), "raio grande e orcamento folgado batem no teto");
  }

  @Test
  void dropsGrowAtMostWithTheAreaOfTheCloud() {
    int small = RainCloudShape.dropsPerTick(3, 1.0, 100000), big = RainCloudShape.dropsPerTick(6, 1.0, 100000);
    assertTrue(big <= small * 4 + 1, "dobrar o raio nao passa de 4x (area): " + small + " -> " + big);
  }

  @Test
  void puffsAreDeterministicInsideTheRadiusAndFormFromTheCenterOut() {
    List<RainCloudShape.Puff> a = RainCloudShape.puffs(42L, 5.0, 12), b = RainCloudShape.puffs(42L, 5.0, 12), other = RainCloudShape.puffs(43L, 5.0, 12);
    assertEquals(12, a.size());
    assertEquals(a, b, "mesma semente, mesmos puffs");
    assertNotEquals(a, other, "outra semente, outros puffs");
    int prevSpawn = -1;
    for (RainCloudShape.Puff p : a) {
      double r = Math.hypot(p.dx(), p.dz());
      assertTrue(r <= 5.0 * RainCloudShape.PUFF_REACH + 1e-9, "dentro do raio: " + r);
      assertTrue(Math.abs(p.dy()) <= RainCloudShape.PUFF_THICKNESS / 2 + 1e-9);
      assertTrue(p.spawnTick() >= prevSpawn, "do centro para a borda");
      assertTrue(p.spawnTick() >= 0 && p.spawnTick() <= RainCloudShape.FORM_TICKS, "forma em cerca de 1 s: " + p.spawnTick());
      prevSpawn = p.spawnTick();
    }
    assertTrue(a.get(a.size() - 1).spawnTick() > a.get(0).spawnTick(), "a formacao leva tempo");
  }

  @Test
  void dropsAreDeterministicPerSeedAndTickAndInsideTheDisk() {
    var a = RainCloudShape.drops(7L, 30, 5.0, 20);
    assertEquals(20, a.size());
    assertEquals(a, RainCloudShape.drops(7L, 30, 5.0, 20));
    assertNotEquals(a, RainCloudShape.drops(8L, 30, 5.0, 20), "outra semente");
    assertNotEquals(a, RainCloudShape.drops(7L, 31, 5.0, 20), "outro tick");
    for (var d : a) {
      assertTrue(Math.hypot(d.dx(), d.dz()) <= 5.0 + 1e-9);
      assertTrue(d.speed() >= RainCloudShape.DROP_SPEED_MIN && d.speed() <= RainCloudShape.DROP_SPEED_MAX);
      assertTrue(d.length() >= RainCloudShape.DROP_LENGTH_MIN && d.length() <= RainCloudShape.DROP_LENGTH_MAX);
    }
    assertTrue(RainCloudShape.drops(7L, 30, 5.0, 0).isEmpty());
  }

  @Test
  void puffsSpawnOnceThenPeriodicallyAndStopBeforeTheEnd() {
    var p = new RainCloudShape.Puff(0, 0, 0, 10);
    int duration = 120;
    assertFalse(RainCloudShape.puffSpawns(p, 9, duration), "antes de nascer");
    assertTrue(RainCloudShape.puffSpawns(p, 10, duration));
    assertFalse(RainCloudShape.puffSpawns(p, 11, duration));
    assertTrue(RainCloudShape.puffSpawns(p, 10 + RainCloudShape.MIST_RESPAWN_TICKS, duration), "renasce");
    int last = 0;
    for (int age = 0; age <= duration; age++) if (RainCloudShape.puffSpawns(p, age, duration)) last = age;
    assertTrue(last <= duration - RainCloudShape.MIST_STOP_BEFORE_END, "para de renascer perto do fim: " + last);
  }

  @Test
  void strengthFormsSustainsAndDissolves() {
    int d = 120;
    assertEquals(0f, RainCloudShape.strength(0, d), 1e-6);
    assertEquals(0f, RainCloudShape.strength(d, d), 1e-6);
    assertEquals(1f, RainCloudShape.strength(60, d), 1e-6);
    float prev = 0f;
    for (int t = 0; t <= RainCloudShape.FORM_TICKS; t++) {
      float s = RainCloudShape.strength(t, d);
      assertTrue(s >= prev && s >= 0f && s <= 1f, "sobe sem voltar na formacao");
      prev = s;
    }
    assertEquals(1f, RainCloudShape.strength(RainCloudShape.FORM_TICKS, d), 1e-6, "formada em 1 s");
    assertEquals(RainCloudShape.Phase.FORMING, RainCloudShape.phase(5, d));
    assertEquals(RainCloudShape.Phase.SUSTAIN, RainCloudShape.phase(60, d));
    assertEquals(RainCloudShape.Phase.DISSOLVING, RainCloudShape.phase(d - 5, d));
    for (int dur : new int[] {1, 2, 10, 40}) {
      for (int t = 0; t <= dur; t++) {
        float s = RainCloudShape.strength(t, dur);
        assertTrue(s >= 0f && s <= 1f, "duracao curta " + dur + " no tick " + t);
      }
    }
  }

  @Test
  void rainStartsInTheSecondHalfOfTheFormationAndFadesOutBeforeTheEnd() {
    int d = 120;
    assertEquals(0f, RainCloudShape.rainIntensity(0, d), 1e-6);
    assertEquals(0f, RainCloudShape.rainIntensity(RainCloudShape.FORM_TICKS / 2, d), 1e-6);
    assertEquals(1f, RainCloudShape.rainIntensity(RainCloudShape.FORM_TICKS, d), 1e-6);
    assertEquals(1f, RainCloudShape.rainIntensity(60, d), 1e-6);
    assertEquals(0f, RainCloudShape.rainIntensity(d, d), 1e-6);
    assertTrue(RainCloudShape.rainIntensity(d - 5, d) < 1f);
  }

  @Test
  void tintsStayInRgbRangeAndFollowTheElementColor() {
    for (int rgb : new int[] {0x000000, 0x96D7FF, 0xFF4400, 0xFFFFFF}) {
      assertEquals(0, RainCloudShape.cloudTint(rgb) >>> 24, "so RGB");
      assertEquals(0, RainCloudShape.streakTint(rgb) >>> 24, "so RGB");
    }
    assertNotEquals(RainCloudShape.cloudTint(0xFF0000), RainCloudShape.cloudTint(0x0000FF), "a cor do elemento entra na nuvem");
    assertEquals(0x9AA3AD, RainCloudShape.mixRgb(0x9AA3AD, 0xFFFFFF, 0f));
    assertEquals(0xFFFFFF, RainCloudShape.mixRgb(0x000000, 0xFFFFFF, 1f));
  }

  @Test
  void discSegmentsAndPuffScaleAreBounded() {
    assertTrue(RainCloudShape.discSegments(0.0) >= RainCloudShape.DISC_MIN_SEGMENTS);
    assertTrue(RainCloudShape.discSegments(100.0) <= RainCloudShape.DISC_SEGMENTS * 2);
    assertEquals(RainCloudShape.PUFF_SCALE_MIN, RainCloudShape.puffScale(0.1), 1e-6);
    assertEquals(RainCloudShape.PUFF_SCALE_MAX, RainCloudShape.puffScale(1000), 1e-6);
  }
}
