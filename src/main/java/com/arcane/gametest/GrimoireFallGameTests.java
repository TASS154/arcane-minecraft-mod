package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.entity.GrimoireEntity;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.item.GrimoireItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Teste em jogo de 30 nov (Everton): o grimorio caido "nao aparentava cair", voava direto para o dono a ~50 blocos,
 * outro jogador nao conseguia recolhe-lo e havia uma sombra solta perto da bancada. Estes testes cobrem o lado do
 * servidor e a decisao de desenho ({@link GrimoireEntity#renderMode()}); o desenho em si (cliente) esta em
 * PENDENTE_HUMANO.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class GrimoireFallGameTests extends GameTestSupport {

  /** Morto no ar: o grimorio cai ate o chao e para ali. */
  @GameTest(template = "empty", timeoutTicks = 100)
  public static void fallenGrimoireFallsToTheGroundAndStops(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h);
    var g = GrimoireEntity.fallen(h.getLevel(), h.absoluteVec(new Vec3(3.5, 6, 3.5)), GrimoireItem.createFor(owner, null), owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    double ground = h.absoluteVec(new Vec3(0, 1, 0)).y; // topo do piso de pedra (y = 0)
    h.succeedWhen(() -> {
      h.assertTrue(Math.abs(g.getY() - ground) < 0.05, "o grimorio ainda nao chegou ao chao (y " + g.getY() + ", chao " + ground + ")");
      h.assertTrue(g.getDeltaMovement().lengthSqr() < 1.0e-6, "no chao ele fica parado");
      h.assertTrue(g.isAlive() && g.isFallen(), "continua caido e inteiro");
      g.discard();
    });
  }

  /** Com o dono por perto (a 5 blocos), o grimorio caido nao se move e e desenhado parado no chao, nao ao lado do dono. */
  @GameTest(template = "empty", timeoutTicks = 60)
  public static void fallenGrimoireStaysPutWithTheOwnerNearby(GameTestHelper h) {
    floor(h);
    var owner = TestPlayers.add(h, casterWith(h));
    owner.moveTo(h.absoluteVec(new Vec3(0.5, 1, 0.5)));
    Vec3 at = h.absoluteVec(new Vec3(5.5, 1, 5.5));
    var g = GrimoireEntity.fallen(h.getLevel(), at, GrimoireItem.createFor(owner, null), owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    h.assertTrue(g.renderMode() == GrimoireEntity.RenderMode.FALLEN, "caido, o livro e desenhado no chao (nao segue o dono)");
    h.runAfterDelay(40, () -> {
      h.assertTrue(g.position().distanceTo(at) < 0.05, "40 ticks depois ainda esta onde caiu (a " + g.position().distanceTo(at) + ")");
      h.assertTrue(g.isAlive(), "e nao sumiu");
      g.discard();
      h.succeed();
    });
  }

  /** Outro jogador recolhe o grimorio caido como portador; o livro continua sendo do dono, e so o dono o recupera. */
  @GameTest(template = "empty")
  public static void anotherPlayerPicksUpTheFallenGrimoireButDoesNotBecomeTheOwner(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h);
    var other = TestPlayers.add(h, casterWith(h));
    var tag = new net.minecraft.nbt.CompoundTag();
    GrimoireAttachments.get(owner).orElseThrow().save(tag);
    var g = GrimoireEntity.fallen(h.getLevel(), h.absoluteVec(new Vec3(3.5, 1, 3.5)), GrimoireItem.createFor(owner, tag), owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    var result = g.interact(other, InteractionHand.MAIN_HAND);
    h.assertTrue(result.consumesAction(), "o outro jogador consegue recolher");
    h.assertTrue(g.isRemoved(), "o grimorio saiu do chao");
    ItemStack carried = ItemStack.EMPTY;
    for (ItemStack s : other.getInventory().items) if (GrimoireItem.contents(s) != null) carried = s;
    h.assertTrue(!carried.isEmpty(), "o livro esta no inventario de quem recolheu");
    h.assertTrue(GrimoireItem.isOwnedBy(carried, owner.getUUID()), "o dono continua o mesmo");
    h.assertTrue(!GrimoireItem.isOwnedBy(carried, other.getUUID()), "quem recolheu nao vira o dono");
    h.succeed();
  }

  /** O dono recupera o proprio grimorio caido com um clique. */
  @GameTest(template = "empty")
  public static void ownerRecoversTheFallenGrimoireByClicking(GameTestHelper h) {
    floor(h);
    var owner = TestPlayers.add(h, casterWith(h));
    var tag = new net.minecraft.nbt.CompoundTag();
    GrimoireAttachments.get(owner).orElseThrow().save(tag);
    var g = GrimoireEntity.fallen(h.getLevel(), h.absoluteVec(new Vec3(3.5, 1, 3.5)), GrimoireItem.createFor(owner, tag), owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    GrimoireAttachments.get(owner).orElseThrow().setGrimoirePresent(false);
    h.assertTrue(g.interact(owner, InteractionHand.MAIN_HAND).consumesAction(), "o clique do dono recolhe");
    h.assertTrue(g.isRemoved(), "o grimorio saiu do chao");
    h.assertTrue(GrimoireAttachments.get(owner).orElseThrow().grimoirePresent(), "o dono voltou a ter o grimorio");
    h.succeed();
  }

  /** Em uso o livro segue o dono; pousado na bancada, fica na bancada (sem desenho solto em outro lugar). */
  @GameTest(template = "empty")
  public static void grimoireRenderModeFollowsItsState(GameTestHelper h) {
    floor(h);
    var owner = TestPlayers.add(h, casterWith(h));
    var g = new GrimoireEntity(com.arcane.registry.ModEntities.GRIMOIRE.get(), h.getLevel());
    g.bind(owner, 1);
    h.assertTrue(g.renderMode() == GrimoireEntity.RenderMode.FOLLOW, "em uso, segue o dono");
    g.setAnchor(h.absolutePos(new BlockPos(3, 1, 3)));
    h.assertTrue(g.renderMode() == GrimoireEntity.RenderMode.DESK, "pousado, fica na bancada");
    g.setAnchor(null);
    h.assertTrue(g.renderMode() == GrimoireEntity.RenderMode.FOLLOW, "recolhido da bancada, volta a seguir o dono");
    h.succeed();
  }
}
