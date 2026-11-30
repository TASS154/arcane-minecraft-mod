package com.arcane.execution.handlers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Corte (QA rodada 5, item 7): +5% por ponto de armadura e escala com a vida restante, com piso de 25%. */
class CutDamageTest {

  @Test
  void armorAddsFivePercentPerPoint() {
    // 10 pontos de armadura: x1,5 sobre o dano base de 3, com vida cheia.
    assertEquals(4.5f, CutEffectHandler.scaledDamage(3f, 10, 20f, 20f, 0.05, 0.25), 1e-4f);
    assertEquals(3f, CutEffectHandler.scaledDamage(3f, 0, 20f, 20f, 0.05, 0.25), 1e-4f);
  }

  @Test
  void damageFollowsRemainingHealthWithAFloor() {
    assertEquals(1.5f, CutEffectHandler.scaledDamage(3f, 0, 10f, 20f, 0.05, 0.25), 1e-4f, "metade da vida, metade do dano");
    assertEquals(0.75f, CutEffectHandler.scaledDamage(3f, 0, 1f, 20f, 0.05, 0.25), 1e-4f, "piso de 25% quando quase sem vida");
    assertEquals(3f, CutEffectHandler.scaledDamage(3f, 0, 30f, 20f, 0.05, 0.25), 1e-4f, "vida acima do maximo (absorcao) conta como cheia");
  }
}
