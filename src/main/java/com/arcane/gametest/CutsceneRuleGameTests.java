package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.config.ArcaneConfig;
import com.arcane.config.WorldRules;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Regra de mundo {@code cutscenes}: alterna com /arcane rules e fica fora dos perfis (nao muda o perfil detectado). Lote proprio: mexe na config global. */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class CutsceneRuleGameTests extends GameTestSupport {

  @GameTest(template = "empty", batch = "cutscene_rule")
  public static void cutscenesRuleTogglesAndLeavesTheProfileAlone(GameTestHelper h) {
    boolean original = ArcaneConfig.CUTSCENES.get();
    boolean listed = false;
    for (var r : WorldRules.ALL) if (r.key().equals("cutscenes")) listed = true;
    h.assertTrue(listed, "a regra cutscenes esta em WorldRules.ALL (alternavel com /arcane rules)");
    h.assertTrue(WorldRules.snapshot().containsKey("cutscenes"), "o estado enviado ao cliente traz a regra");
    try {
      ArcaneConfig.CUTSCENES.set(true);
      double profileBefore = WorldRules.profile();
      h.assertTrue(WorldRules.advance("cutscenes"), "advance reconhece a chave");
      h.assertTrue(!ArcaneConfig.CUTSCENES.get() && WorldRules.snapshot().get("cutscenes") == 0.0, "desliga");
      h.assertTrue(WorldRules.profile() == profileBefore, "desligar a cutscene nao muda o perfil detectado");
      h.assertTrue(WorldRules.advance("cutscenes"), "advance reconhece a chave de novo");
      h.assertTrue(ArcaneConfig.CUTSCENES.get() && WorldRules.snapshot().get("cutscenes") == 1.0, "liga de novo");
      h.assertTrue(WorldRules.profile() == profileBefore, "ligar tambem nao muda o perfil");
      for (int p = 1; p <= WorldRules.PROFILES.length; p++) {
        ArcaneConfig.CUTSCENES.set(false);
        double before = WorldRules.profile();
        ArcaneConfig.CUTSCENES.set(true);
        h.assertTrue(WorldRules.profile() == before, "perfil " + p + ": a regra nao entra na comparacao");
      }
      h.succeed();
    } finally {
      ArcaneConfig.CUTSCENES.set(original);
    }
  }

  @GameTest(template = "empty", batch = "cutscene_rule_profile")
  public static void applyingAProfileKeepsTheCutsceneRule(GameTestHelper h) {
    boolean original = ArcaneConfig.CUTSCENES.get();
    var saved = WorldRules.snapshot();
    try {
      ArcaneConfig.CUTSCENES.set(false);
      for (int p = 1; p <= WorldRules.PROFILES.length; p++) {
        WorldRules.applyProfile(p);
        h.assertTrue(!ArcaneConfig.CUTSCENES.get(), "o perfil " + p + " nao mexe na regra cutscenes");
        h.assertTrue(WorldRules.profile() == p, "o perfil " + p + " continua detectado com a cutscene desligada");
      }
      h.succeed();
    } finally {
      for (var r : WorldRules.ALL) if (!r.key().equals("profile")) r.set().accept(saved.get(r.key()));
      WorldRules.refresh();
      ArcaneConfig.CUTSCENES.set(original);
    }
  }
}
