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
    // Potencia base 2: afeta 1 efeito, entao paga 2 x 1,5 = 3 (acrescimo de 1 sobre a base que ja existia).
    int without = cost(g("self"), g("damage"), g("damage"));
    int with = cost(g("self"), g("damage"), g("damage"), g("power"));
    assertEquals(3, with - without, "a Potencia sobre um efeito custa 3 (2 de base + 1 de acrescimo)");
  }

  @Test
  void powerOnAGroupChargesPerAffectedGlyph() {
    // Grupo com 2 efeitos: 2 x 1,5 x 1,5 = 4,5 (base 2 + acrescimo 2,5). Arredondado para cima no total.
    int without = cost(g("self"), g("group"), g("damage"), g("damage"), g("end_group"));
    int with = cost(g("self"), g("group"), g("damage"), g("damage"), g("end_group"), g("power"));
    assertEquals(5, with - without, "com 2 glifos afetados, a Potencia custa 2 x 1,5 x 1,5 = 4,5 (arredondado no total)");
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
