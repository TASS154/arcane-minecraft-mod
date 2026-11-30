package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.config.ArcaneConfig;
import com.arcane.execution.PlayerDeaths;
import com.arcane.grimoire.GlyphKnowledge;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.inscription.InscriptionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Rodada 5 do QA, itens 6, 7 e 11: Reanimar Jogador (uma vez por morte, com Potencia, custo de metade da vida), Corte
 * (alvo unico, dano por armadura e vida) e custo pelo valor final dos modificadores. Os testes de Reanimar mexem no
 * registro global de mortes ({@link PlayerDeaths}), por isso ficam num lote proprio.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class ReviveCutCostGameTests extends GameTestSupport {

  /** Jogador de teste que morre no ponto relativo (x, z), registrado como o servidor faria no LivingDeathEvent. */
  private static ServerPlayer diedAt(GameTestHelper h, double x, double z) {
    ServerPlayer dead = casterWith(h);
    Vec3 pos = h.absoluteVec(new Vec3(x, 1, z));
    dead.moveTo(pos.x, pos.y, pos.z);
    PlayerDeaths.onDeath(new LivingDeathEvent(dead, h.getLevel().damageSources().genericKill()));
    return dead;
  }

  private static void learnGlyphs(ServerPlayer player, String... ids) {
    var grimoire = GrimoireAttachments.get(player).orElseThrow();
    for (String id : ids) grimoire.learnGlyph(new ResourceLocation("arcane", id), GlyphKnowledge.MASTERED);
  }

  private static int baseCost(GlyphInstance... glyphs) {
    return InscriptionCompiler.compile(new Inscription(List.of(glyphs))).baseManaCost();
  }

  @GameTest(template = "empty", batch = "isolated_revive")
  public static void reviveWithoutPowerDoesNothing(GameTestHelper h) {
    floor(h);
    PlayerDeaths.clearAll();
    ServerPlayer caster = casterWith(h);
    learnGlyphs(caster, "revive");
    ServerPlayer dead = diedAt(h, 5, 5);
    float before = caster.getHealth();
    cast(h, caster, g("self"), g("revive"));
    h.assertTrue(!PlayerDeaths.pending(dead.getUUID()), "sem Potencia, a morte nao e desfeita");
    h.assertTrue(caster.getHealth() == before, "e o conjurador nao paga vida");
    PlayerDeaths.clearAll();
    h.succeed();
  }

  @GameTest(template = "empty", batch = "isolated_revive")
  public static void revivePlayerWithPowerReturnsHalfHealthAtDeathPoint(GameTestHelper h) {
    floor(h);
    PlayerDeaths.clearAll();
    ServerPlayer caster = casterWith(h);
    learnGlyphs(caster, "revive", "power");
    ServerPlayer dead = diedAt(h, 5, 5);
    Vec3 deathPoint = dead.position();
    float before = caster.getHealth();
    cast(h, caster, g("self"), g("revive"), g("power"));
    h.assertTrue(PlayerDeaths.pending(dead.getUUID()), "com Potencia, a morte fica marcada para ser desfeita");
    h.assertTrue(Math.abs(caster.getHealth() - before / 2f) < 0.01f,
        "o conjurador paga metade da vida restante (" + caster.getHealth() + " de " + before + ")");
    PlayerDeaths.onRespawn(new PlayerEvent.PlayerRespawnEvent(dead, false));
    h.assertTrue(dead.position().distanceTo(deathPoint) < 0.5, "o jogador volta ao ponto da morte");
    h.assertTrue(Math.abs(dead.getHealth() - dead.getMaxHealth() * ArcaneConfig.REVIVE_HEALTH_SHARE.get()) < 0.01,
        "volta com a parcela configurada da vida maxima (" + dead.getHealth() + ")");
    h.assertTrue(!PlayerDeaths.awaitingRespawn(dead.getUUID()), "a morte some depois de desfeita");
    PlayerDeaths.clearAll();
    h.succeed();
  }

  @GameTest(template = "empty", batch = "isolated_revive")
  public static void reviveNeedsADeathNearbyAndCostsNothingWhenNoneIs(GameTestHelper h) {
    floor(h);
    PlayerDeaths.clearAll();
    ServerPlayer caster = casterWith(h);
    learnGlyphs(caster, "revive", "power");
    float before = caster.getHealth();
    cast(h, caster, g("self"), g("revive"), g("power"));
    h.assertTrue(caster.getHealth() == before, "sem morte por perto, nada e pago");
    // Morte longe (fora do raio de 16 blocos): nao conta.
    ServerPlayer far = diedAt(h, 60, 60);
    cast(h, caster, g("self"), g("revive"), g("power"));
    h.assertTrue(!PlayerDeaths.pending(far.getUUID()), "morte fora do raio nao e desfeita");
    h.assertTrue(caster.getHealth() == before, "e nada e pago");
    PlayerDeaths.clearAll();
    h.succeed();
  }

  @GameTest(template = "empty", batch = "isolated_revive")
  public static void reviveWorksOncePerDeath(GameTestHelper h) {
    floor(h);
    PlayerDeaths.clearAll();
    ServerPlayer caster = casterWith(h);
    learnGlyphs(caster, "revive", "power");
    ServerPlayer dead = diedAt(h, 5, 5);
    cast(h, caster, g("self"), g("revive"), g("power"));
    float afterFirst = caster.getHealth();
    cast(h, caster, g("self"), g("revive"), g("power"));
    h.assertTrue(caster.getHealth() == afterFirst, "a mesma morte nao volta duas vezes");
    h.assertTrue(PlayerDeaths.pending(dead.getUUID()), "continua marcada uma so vez");
    PlayerDeaths.clearAll();
    h.succeed();
  }

  @GameTest(template = "empty", batch = "isolated_revive")
  public static void reviveForgetsDeathsOutsideTheWindow(GameTestHelper h) {
    floor(h);
    PlayerDeaths.clearAll();
    ServerPlayer dead = diedAt(h, 5, 5);
    long now = h.getLevel().getGameTime();
    Vec3 near = h.absoluteVec(new Vec3(5, 1, 5));
    h.assertTrue(PlayerDeaths.revivable(h.getLevel(), near, 16, now).isPresent(), "logo depois da morte, ela conta");
    long afterWindow = now + ArcaneConfig.REVIVE_WINDOW_SECONDS.get() * 20L + 1;
    h.assertTrue(PlayerDeaths.revivable(h.getLevel(), near, 16, afterWindow).isEmpty(), "passada a janela, nao conta mais");
    PlayerDeaths.onRespawn(new PlayerEvent.PlayerRespawnEvent(dead, false));
    h.assertTrue(!PlayerDeaths.awaitingRespawn(dead.getUUID()), "renascer sem Reanimar tira a morte do registro");
    PlayerDeaths.clearAll();
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void cutHitsOnlyOneTargetEvenInsideAnAura(GameTestHelper h) {
    floor(h);
    ServerPlayer caster = casterWith(h);
    learnGlyphs(caster, "cut");
    var a = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(5, 1, 3));
    var b = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(5, 1, 4));
    float aBefore = a.getHealth();
    float bBefore = b.getHealth();
    cast(h, caster, g("aura", "radius", 6.0), g("cut"));
    int hurt = (a.getHealth() < aBefore ? 1 : 0) + (b.getHealth() < bBefore ? 1 : 0);
    h.assertTrue(hurt == 1, "Corte e de alvo unico: feriu " + hurt + " criaturas, esperado 1");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void cutCostsThreeManaOnTopOfTheForm(GameTestHelper h) {
    // Forma Eu (1) + Corte (3).
    h.assertTrue(baseCost(g("self"), g("cut")) == 4, "o Corte custa 3 de mana");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void powerRaisesTheCostOfTheEffectItAffects(GameTestHelper h) {
    // Sem Potencia: Eu (1) + Dano 4 (2) = 3.
    h.assertTrue(baseCost(g("self"), g("damage", "amount", 4.0)) == 3, "custo base do Dano 4");
    // Com Potencia: o Dano passa de 4 para 6 (x1,5) e o custo sai do valor final, nao do escrito:
    // Eu 1 + Potencia 2 + sobretaxa da Potencia 1 + Dano 6 (2 x 1,587 = 3,17): 7,17, arredondado para 8.
    h.assertTrue(baseCost(g("self"), g("damage", "amount", 4.0), g("power")) == 8,
        "custo da Potencia usa o dano final (6), nao o escrito (4)");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void rangeRaisesTheCostOfTheForm(GameTestHelper h) {
    // Toque (2) + Dano 4 (2) = 4, com alcance padrao 3.
    h.assertTrue(baseCost(g("touch"), g("damage", "amount", 4.0)) == 4, "custo base do Toque");
    // Com Alcance: o alcance vai de 3 para 4,5 (x1,5). Custo final: (Toque 2 + Alcance 1 + Dano 2) x 1,5^1,25 = 8,30 -> 9.
    h.assertTrue(baseCost(g("touch"), g("more_range"), g("damage", "amount", 4.0)) == 9,
        "o custo do Alcance usa o alcance final");
    h.succeed();
  }
}
