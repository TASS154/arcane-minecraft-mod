package com.arcane;

import com.arcane.entity.HydraGait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Andar e transicoes da Hidra dos modelos do Blockbench (logica pura). */
class HydraGaitTest {
  static final HydraGait.Params P = HydraGait.Params.DEFAULT;

  @Test
  void diagonalLegsMoveTogetherAndOppositesInAntiphase() {
    for (double c = 0; c < 1; c += 0.07) {
      assertEquals(HydraGait.thigh(0, c, 1, P), HydraGait.thigh(3, c, 1, P), 1e-9, "pata 0 com a 3");
      assertEquals(HydraGait.thigh(1, c, 1, P), HydraGait.thigh(2, c, 1, P), 1e-9, "pata 1 com a 2");
      assertEquals(HydraGait.thigh(0, c, 1, P), HydraGait.thigh(1, c + 0.5, 1, P), 1e-9, "em oposicao");
    }
  }

  @Test
  void cycleIsContinuousAndBounded() {
    for (int leg = 0; leg < HydraGait.LEGS; leg++) {
      assertEquals(HydraGait.thigh(leg, 0.0, 1, P), HydraGait.thigh(leg, 1.0, 1, P), 1e-9, "fecha o ciclo sem salto");
      assertEquals(HydraGait.lift(leg, 0.0, 1, P), HydraGait.lift(leg, 1.0, 1, P), 1e-9);
      double prevT = HydraGait.thigh(leg, 0, 1, P), prevL = HydraGait.lift(leg, 0, 1, P);
      for (double c = 0.01; c <= 1.0001; c += 0.01) {
        double t = HydraGait.thigh(leg, c, 1, P), l = HydraGait.lift(leg, c, 1, P);
        assertTrue(Math.abs(t) <= P.swingDeg() + 1e-9);
        assertTrue(l >= 0 && l <= P.liftDeg() + 1e-9, "joelho dobra so para um lado");
        assertTrue(Math.abs(t - prevT) < 2.5 && Math.abs(l - prevL) < 3.5, "sem saltos entre quadros (c=" + c + ")");
        prevT = t;
        prevL = l;
      }
    }
  }

  @Test
  void footIsLiftedOnlyWhileCarriedForward() {
    // o pe esta no ar quando a coxa vai de tras para a frente (xRot passa de positivo para negativo): a derivada da coxa e negativa
    for (double c = 0.005; c < 1; c += 0.01) {
      double slope = HydraGait.thigh(0, c + 0.0001, 1, P) - HydraGait.thigh(0, c, 1, P);
      double lift = HydraGait.lift(0, c, 1, P);
      if (lift > 1e-6) assertTrue(slope < 0 || Math.abs(slope) < 1e-9, "no ar o pe vai para a frente (c=" + c + ")");
    }
    assertEquals(0.0, HydraGait.lift(0, 0.25, 1, P), 1e-9, "no apoio a pata nao sobe");
  }

  @Test
  void standingStillMeansNoSwing() {
    for (int leg = 0; leg < HydraGait.LEGS; leg++) {
      assertEquals(0.0, HydraGait.thigh(leg, 0.37, 0, P), 1e-9);
      assertEquals(0.0, HydraGait.lift(leg, 0.8, 0, P), 1e-9);
    }
  }

  @Test
  void strideScalesWithDistance() {
    assertEquals(0.5, HydraGait.cycleAdvance(2.0, 4.0), 1e-9);
    assertEquals(0.0, HydraGait.cycleAdvance(2.0, 0.0), 1e-9);
    assertEquals(0.0, HydraGait.walkAmount(0.0, 0.08), 1e-9);
    assertEquals(1.0, HydraGait.walkAmount(0.3, 0.08), 1e-9);
  }

  @Test
  void approachNeverOvershootsAndConverges() {
    double v = 0;
    double prev = 0;
    for (int i = 0; i < 80; i++) {
      v = HydraGait.approach(v, 1.0, 1, P.poseRate());
      assertTrue(v >= prev - 1e-12 && v <= 1.0, "monotono e sem passar do alvo");
      prev = v;
    }
    assertTrue(v > 0.999);
    assertEquals(0.3, HydraGait.approach(0.3, 1.0, 0, P.poseRate()), 1e-12, "sem tempo, sem mudanca");
    // passo em dois pedacos = passo inteiro (independe da taxa de quadros)
    double a = HydraGait.approach(HydraGait.approach(0, 1, 2, 0.2), 1, 3, 0.2), b = HydraGait.approach(0, 1, 5, 0.2);
    assertEquals(b, a, 1e-12);
  }
}
