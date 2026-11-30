package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.Phase4Service;
import com.arcane.inscribing.ItemDrawings;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Rodada 5 de QA, item 2: Dispel (desarma o que tem Persistencia, destroi o resto, tira o Condutor) e o Condutor como
 * glifo proprio (atrai o raio para criatura, jogador ou bloco). Os testes do Condutor usam lotes proprios porque o
 * registro de condutores e global ({@link Phase4Service}).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class DispelConductGameTests extends GameTestSupport {

  /** Desenhos de criatura: um com Persistencia e um sem; o Dissipar desarma um e destroi o outro. */
  @GameTest(template = "empty")
  public static void dispelDisarmsPersistentDrawingsAndDestroysTheRest(GameTestHelper h) {
    floor(h);
    Pig caster = pig(h, 3, 1);
    Pig cow = pig(h, 3, 3);
    long now = h.getLevel().getGameTime();
    ItemDrawings.storeIn(cow.getPersistentData(), List.of(objectSpell("common_perm", now, true), objectSpell("common_perm", now, false)));
    h.assertTrue(ItemDrawings.listIn(cow.getPersistentData()).size() == 2, "comeca com dois desenhos");
    cast(h, caster, g("aura", "radius", 4.0), g("dispel"));
    h.assertTrue(ItemDrawings.listIn(cow.getPersistentData()).isEmpty(), "nenhum fica ativo");
    h.assertTrue(ItemDrawings.dormantCountIn(cow.getPersistentData()) == 1, "so o de Persistencia fica desarmado");
    // Ainda desarmado antes do tempo (config dispelDisarmSeconds, padrao 60 s = 1200 ticks)
    ItemDrawings.wakeIn(cow.getPersistentData(), now + 600);
    h.assertTrue(ItemDrawings.listIn(cow.getPersistentData()).isEmpty(), "ainda desarmado no meio do tempo");
    ItemDrawings.wakeIn(cow.getPersistentData(), now + 60 * 20 + 1);
    h.assertTrue(ItemDrawings.listIn(cow.getPersistentData()).size() == 1, "volta sozinho depois do tempo");
    h.assertTrue(ItemDrawings.dormantCountIn(cow.getPersistentData()) == 0, "sem mais nada desarmado");
    h.succeed();
  }

  /** O objeto que a criatura segura tambem e desarmado pelo Dissipar. */
  @GameTest(template = "empty")
  public static void dispelDisarmsTheDrawingsOfWhatTheCreatureHolds(GameTestHelper h) {
    floor(h);
    Pig caster = pig(h, 3, 1);
    Pig cow = pig(h, 3, 3);
    ItemStack sword = new ItemStack(Items.IRON_SWORD);
    ItemDrawings.add(sword, objectSpell("common_perm", h.getLevel().getGameTime(), true));
    cow.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
    cast(h, caster, g("aura", "radius", 4.0), g("dispel"));
    h.assertTrue(ItemDrawings.count(sword) == 0, "o desenho da espada saiu de uso");
    h.assertTrue(ItemDrawings.dormantCount(sword) == 1, "e esta desarmado, com Persistencia");
    h.succeed();
  }

  /** Condutor e um glifo proprio: o Eletrificar sozinho nao atrai raio. */
  @GameTest(template = "empty", batch = "isolated_conductor_electrify")
  public static void electrifyNoLongerAttractsLightning(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    Pig conductor = pig(h, 1, 1);
    cast(h, conductor, g("self"), g("electrify"));
    var bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
    bolt.setVisualOnly(true);
    Vec3 far = h.absoluteVec(new Vec3(6.5, 1, 6.5));
    bolt.moveTo(far.x, far.y, far.z);
    h.getLevel().addFreshEntity(bolt);
    h.assertTrue(bolt.position().distanceTo(conductor.position()) > 3.0, "o Eletrificar nao atrai o raio");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** Condutor num bloco: o toque no bloco de pedra registra o condutor, e o Dissipar no mesmo bloco o tira. */
  @GameTest(template = "empty", batch = "isolated_conductor_block")
  public static void conductorOnABlockIsDispelledByTouchingIt(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    Pig caster = pig(h, 3, 1);
    h.setBlock(new BlockPos(3, 1, 4), Blocks.STONE);
    cast(h, caster, g("touch"), g("conduct"));
    h.assertTrue(Phase4Service.conductorCount() == 1, "o bloco virou condutor");
    cast(h, caster, g("touch"), g("dispel"));
    h.assertTrue(Phase4Service.conductorCount() == 0, "Dissipar no bloco tira o condutor");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** O raio que cai perto de um condutor de bloco vai para o bloco. */
  @GameTest(template = "empty", batch = "isolated_conductor_block_bolt")
  public static void lightningIsDrawnToAConductingBlock(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    BlockPos block = new BlockPos(5, 1, 5);
    h.setBlock(block, Blocks.STONE);
    Phase4Service.addConductor(h.getLevel(), h.absolutePos(block), 200);
    var bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
    bolt.setVisualOnly(true);
    Vec3 near = h.absoluteVec(new Vec3(3.5, 1, 3.5));
    bolt.moveTo(near.x, near.y, near.z);
    h.getLevel().addFreshEntity(bolt);
    Vec3 target = Vec3.atCenterOf(h.absolutePos(block));
    h.assertTrue(bolt.position().distanceTo(target) < 1.0, "o raio caiu no bloco condutor (a " + bolt.position().distanceTo(target) + ")");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** Dissipar no jogador ou na criatura tira o condutor dela (e so o dela). */
  @GameTest(template = "empty", batch = "isolated_conductor_dispel_self")
  public static void dispelOnTheConductorRemovesIt(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    Pig conductor = pig(h, 3, 1);
    cast(h, conductor, g("self"), g("conduct"));
    h.assertTrue(Phase4Service.conductorCount() == 1, "o condutor esta ativo");
    cast(h, conductor, g("self"), g("dispel"));
    h.assertTrue(Phase4Service.conductorCount() == 0, "Dissipar em si mesmo tira o condutor");
    Phase4Service.clearAll();
    h.succeed();
  }
}
