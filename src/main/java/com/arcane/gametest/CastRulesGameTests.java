package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.CastingService;
import com.arcane.execution.PrecisionSnapshot;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.inscription.Inscription;
import com.arcane.ritual.RitualService;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Rodada 5 de QA, item 2: regras de conjuracao. Toque e Foco sem alvo nao gastam mana; Carinho so cura animais; o
 * ritual lendario exige circulo de raio 16 (o custo da Potencia e conferido em {@code PowerCostTest}, sem o jogo).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class CastRulesGameTests extends GameTestSupport {

  /** Toque sem nada ao alcance: falha, nao gasta mana e nao dispara. */
  @GameTest(template = "empty")
  public static void touchWithNoTargetFailsWithoutMana(GameTestHelper h) {
    floor(h);
    var player = learn(casterWith(h), "touch", "damage");
    var spell = new Inscription(List.of(g("touch"), g("damage", "amount", 2.0)));
    double before = GrimoireAttachments.getManaOrCreate(player).current();
    var result = CastingService.tryCast(player, spell, PrecisionSnapshot.of(spell));
    h.assertTrue(!result.success(), "o toque vazio falha");
    h.assertTrue("message.arcane.touch.no_target".equals(result.message()), "mensagem do toque sem alvo: " + result.message());
    h.assertTrue(GrimoireAttachments.getManaOrCreate(player).current() == before, "nao gastou mana");
    h.succeed();
  }

  /** Foco sem criatura viva na mira: mesma regra (ja era assim; o teste fixa o comportamento). */
  @GameTest(template = "empty")
  public static void focusWithNoCreatureFailsWithoutMana(GameTestHelper h) {
    floor(h);
    var player = learn(casterWith(h), "focus", "damage");
    var spell = new Inscription(List.of(g("focus"), g("damage", "amount", 2.0)));
    double before = GrimoireAttachments.getManaOrCreate(player).current();
    var result = CastingService.tryCast(player, spell, PrecisionSnapshot.of(spell));
    h.assertTrue(!result.success(), "o foco vazio falha");
    h.assertTrue(GrimoireAttachments.getManaOrCreate(player).current() == before, "nao gastou mana");
    h.succeed();
  }

  /** Toque com alvo ao alcance continua funcionando. */
  @GameTest(template = "empty")
  public static void touchWithATargetStillWorks(GameTestHelper h) {
    floor(h);
    Pig caster = pig(h, 3, 1);
    Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 4));
    float before = zombie.getHealth();
    cast(h, caster, g("touch"), g("damage", "amount", 2.0));
    h.assertTrue(zombie.getHealth() < before, "o toque feriu quem estava ao alcance");
    h.succeed();
  }

  /** Carinho so mostra coracoes: nao cura o animal (teste em jogo de 30 nov), nem a criatura hostil. */
  @GameTest(template = "empty")
  public static void petShowsHeartsWithoutHealing(GameTestHelper h) {
    floor(h);
    Pig caster = pig(h, 3, 1);
    var cow = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(3, 1, 3));
    var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 3));
    cow.hurt(h.getLevel().damageSources().generic(), 6.0f);
    zombie.hurt(h.getLevel().damageSources().generic(), 6.0f);
    float cowBefore = cow.getHealth();
    float zombieBefore = zombie.getHealth();
    cast(h, caster, g("aura", "radius", 4.0), g("pet"));
    h.assertTrue(Math.abs(cow.getHealth() - cowBefore) < 0.01f, "o Carinho nao cura o animal: " + (cow.getHealth() - cowBefore));
    h.assertTrue(Math.abs(zombie.getHealth() - zombieBefore) < 0.01f, "a criatura hostil nao e curada");
    h.succeed();
  }

  /** Lendario precisa de circulo de raio 16: com raio 8 e Estrela do Nether (acima de 300%), nao vira lendario. */
  @GameTest(template = "ritual_arena")
  public static void legendaryNeedsAMajorCircle(GameTestHelper h) {
    arena(h);
    RitualService.drawCircle(h.getLevel(), altarAbs(h), 8);
    Pig caster = pigAt(h, 17, 10);
    var result = ritual(h, caster, stock(Blocks.LIGHTNING_ROD.asItem(), 1, Items.NETHER_STAR, 1), true, g("self"), g("weather", "mode", 2.0));
    h.assertTrue(!"legendary".equals(result.detail()), "o circulo de raio 8 nao rende lendario");
    h.assertTrue(!result.success(), "sem lendario, o clima de nivel 4 nao sai: " + result.outcome());
    h.succeed();
  }
}
