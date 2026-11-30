package com.arcane.inscription;

import com.arcane.TestGlyphs;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.arcane.TestGlyphs.g;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Rodada 3 de QA, item 6: cada glifo afetado pela Potencia multiplica o custo dela por 1,5 (fator em
 * {@link SpellLimits#powerPerAffected()}). Os numeros aqui usam um multiplicador de glifos igual a 1 (todos gratis),
 * assim o custo e exato e a diferenca isola a Potencia.
 */
class PowerCostTest {
  @BeforeAll
  static void loadGlyphs() {
    TestGlyphs.load();
    SpellLimits.set(10, 1.3, 24); // sem sobretaxa exponencial nesta conta
  }

  @AfterAll
  static void restoreLimits() {
    SpellLimits.reset();
  }

  private static int cost(GlyphInstance... glyphs) {
    return InscriptionCompiler.compile(new Inscription(List.of(glyphs))).baseManaCost();
  }

  @Test
  void powerOnOneEffectCostsItsBaseTimesOnePointFiveExtra() {
    // Potencia base 2 + acrescimo 1 (2 x 1,5^1 - 2 x 1) = 3, e o Dano passa de 4 para 6: o custo dele sobe de 2 para
    // 3,17 pelo valor final (rodada 5, item 11). Total 2 + 1 + 1,17 = 4,17, arredondado para 5.
    int without = cost(g("self"), g("damage"), g("damage"));
    int with = cost(g("self"), g("damage"), g("damage"), g("power"));
    assertEquals(5, with - without, "a Potencia custa 2 de base + 1 de acrescimo, e o dano final (6) custa mais: 4,17 arredondado para 5");
  }

  @Test
  void powerOnAGroupChargesPerAffectedGlyph() {
    // Grupo com 2 efeitos: base 2 + acrescimo 2,5 (2 x 1,5^2 - 2 x 1) = 4,5, mais o custo final dos dois danos
    // (4 -> 6: 2 x 1,17 = 2,35). Total 6,85, arredondado para 7.
    int without = cost(g("self"), g("group"), g("damage"), g("damage"), g("end_group"));
    int with = cost(g("self"), g("group"), g("damage"), g("damage"), g("end_group"), g("power"));
    assertEquals(7, with - without, "com 2 glifos afetados, a Potencia custa 4,5 e os danos finais, 2,35 a mais: 6,85 arredondado para 7");
  }

  @Test
  void powerKeepsReachingTheWholeGroup() {
    // Sanidade do alcance: o grupo inteiro recebe a Potencia (nao so o ultimo efeito).
    var plan = InscriptionCompiler.compile(new Inscription(List.of(g("self"), g("group"), g("damage"), g("damage"),
        g("end_group"), g("power"))));
    assertEquals(2, plan.allEffectsInOrder().size());
    assertTrue(plan.allEffectsInOrder().stream().allMatch(e -> e.parameters().get("amount") > 4.0),
        "os dois danos ganharam os 50% da Potencia");
  }
}
