package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.ambient.AmbientFieldResolver;
import com.arcane.ambient.CrystalFragments;
import com.arcane.ambient.ManaPoisoningService;
import com.arcane.block.ManaCrystalBlock;
import com.arcane.config.ArcaneConfig;
import com.arcane.execution.EnvironmentalSnapshot;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.registry.ModBlocks;
import com.arcane.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Rodada 5 de QA, item 5: fragmentos de cristal de mana. Drop de 20% (sem Toque de Seda), Toque de Seda com teto de 16x e
 * zona menos uma, fragmento no chao ou em moldura perto (x1,5), no inventario (x2), container que nao conta, e o contador de
 * exposicao com subida e descida assimetricas. Os sorteios usam o loot real do bloco.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class CrystalFragmentGameTests extends GameTestSupport {

  private static final int DROP_TRIALS = 2000;

  /** Quebra um cristal com a ferramenta dada, pelo loot real do bloco. */
  static List<ItemStack> crystalDrops(GameTestHelper h, BlockState state, ItemStack tool) {
    LootParams.Builder builder = new LootParams.Builder(h.getLevel())
        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(h.absolutePos(BlockPos.ZERO)))
        .withParameter(LootContextParams.TOOL, tool);
    return state.getBlock().getDrops(state, builder);
  }

  /**
   * Jogador falso no canto da area de teste (perto de (0,0)). Nao entra no mundo (sem TestPlayers): os testes de fragmento
   * so leem inventario, posicao e nivel do jogador.
   */
  static ServerPlayer playerAtCorner(GameTestHelper h) {
    ServerPlayer p = casterWith(h);
    Vec3 at = h.absoluteVec(new Vec3(0.5, 1, 0.5));
    p.moveTo(at.x, at.y, at.z);
    return p;
  }

  @GameTest(template = "empty")
  public static void silkTouchTakesTheWholeCrystalWithoutAFragment(GameTestHelper h) {
    ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE);
    silk.enchant(Enchantments.SILK_TOUCH, 1);
    BlockState state = ModBlocks.MANA_CRYSTAL.get().defaultBlockState();
    for (int i = 0; i < 300; i++) {
      List<ItemStack> drops = crystalDrops(h, state, silk);
      h.assertTrue(drops.size() == 1, "Toque de Seda devolve um item so (" + drops.size() + ")");
      ItemStack d = drops.get(0);
      h.assertTrue(d.is(ModItems.MANA_CRYSTAL.get()) && ManaCrystalBlock.isSilkStack(d),
          "o item e o cristal inteiro marcado como Toque de Seda");
    }
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void normalBreakDropsAmethystAndAFragmentAtTwentyPercent(GameTestHelper h) {
    ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
    BlockState state = ModBlocks.MANA_CRYSTAL.get().defaultBlockState();
    int fragments = 0;
    for (int i = 0; i < DROP_TRIALS; i++) {
      List<ItemStack> drops = crystalDrops(h, state, pick);
      h.assertTrue(drops.stream().anyMatch(s -> s.is(Items.AMETHYST_SHARD)), "sem Toque de Seda sai ametista");
      h.assertTrue(drops.stream().noneMatch(s -> s.is(ModItems.MANA_CRYSTAL.get())),
          "sem Toque de Seda nao sai o cristal inteiro");
      if (drops.stream().anyMatch(s -> s.is(ModItems.MANA_CRYSTAL_FRAGMENT.get()))) fragments++;
    }
    double rate = fragments / (double) DROP_TRIALS;
    // Chance configurada (20% aprovado). Desvio padrao de 2000 sorteios ~0,9 pontos; 6 pontos e uma folga de ~6 sigmas.
    double chance = ArcaneConfig.CRYSTAL_FRAGMENT_CHANCE.get();
    h.assertTrue(Math.abs(rate - chance) < 0.06,
        "fragmento na taxa configurada (" + chance + "): taxa medida " + rate);
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void silkPlacementKeepsTheSilkStateOnlyWhenMarked(GameTestHelper h) {
    BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    BlockState fromSilk = ModBlocks.MANA_CRYSTAL.get().getStateForPlacement(
        new BlockPlaceContext(h.getLevel(), null, InteractionHand.MAIN_HAND, ManaCrystalBlock.silkStack(), hit));
    h.assertTrue(fromSilk.getValue(ManaCrystalBlock.SILK), "colocado a partir do Toque de Seda vira SILK");
    BlockState plain = ModBlocks.MANA_CRYSTAL.get().getStateForPlacement(
        new BlockPlaceContext(h.getLevel(), null, InteractionHand.MAIN_HAND, new ItemStack(ModItems.MANA_CRYSTAL.get()), hit));
    h.assertTrue(!plain.getValue(ManaCrystalBlock.SILK), "sem a marca nao e SILK");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void silkCrystalCapsAtSixteenTimesAndPoisonsOneZoneLess(GameTestHelper h) {
    h.setBlock(new BlockPos(1, 1, 1), ModBlocks.MANA_CRYSTAL.get());
    EnvironmentalSnapshot plain = AmbientFieldResolver.resolve(h.getLevel(), h.absolutePos(new BlockPos(3, 1, 3)));
    h.assertTrue(plain.potencyMultiplier() == 32.0 && ManaPoisoningService.zoneOf(plain) == 5,
        "cristal comum na zona 5 vale x32 (" + plain.potencyMultiplier() + ")");
    h.setBlock(new BlockPos(1, 1, 1), ModBlocks.MANA_CRYSTAL.get().defaultBlockState().setValue(ManaCrystalBlock.SILK, true));
    EnvironmentalSnapshot silk = AmbientFieldResolver.resolve(h.getLevel(), h.absolutePos(new BlockPos(3, 1, 3)));
    h.assertTrue(silk.potencyMultiplier() == 16.0, "Toque de Seda tem teto de 16x (" + silk.potencyMultiplier() + ")");
    h.assertTrue(ManaPoisoningService.zoneOf(silk) == 4, "Toque de Seda perde uma zona (zona " + ManaPoisoningService.zoneOf(silk) + ")");
    h.assertTrue(silk.poisoningExposureRate() < plain.poisoningExposureRate(), "o veneno do Toque de Seda e menor");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void fragmentInTheInventoryBoostsByTheCarryMultiplier(GameTestHelper h) {
    ServerPlayer p = playerAtCorner(h);
    h.assertTrue(CrystalFragments.boost(p) == 1.0, "sem fragmento nada muda");
    p.getInventory().add(new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    double carry = ArcaneConfig.CRYSTAL_FRAGMENT_CARRY_MULTIPLIER.get();
    h.assertTrue(CrystalFragments.boost(p) == carry, "no inventario o multiplicador e " + carry);
    h.assertTrue(CrystalFragments.forCaster(p, EnvironmentalSnapshot.NEUTRAL).potencyMultiplier() == carry,
        "o poder da conjuracao recebe o mesmo multiplicador");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void groundFragmentBoostsOnlyWithinTheRadius(GameTestHelper h) {
    ServerPlayer p = playerAtCorner(h);
    double near = ArcaneConfig.CRYSTAL_FRAGMENT_NEAR_MULTIPLIER.get();
    ItemEntity item = new ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    item.setPos(h.absoluteVec(new Vec3(3.5, 1, 3.5)));
    item.setPickUpDelay(1000);
    h.getLevel().addFreshEntity(item);
    h.assertTrue(CrystalFragments.boost(p) == near, "fragmento no chao a ~4 blocos vale x" + near);
    item.discard();
    ItemEntity far = new ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    far.setPos(h.absoluteVec(new Vec3(6.5, 1, 6.5)));
    far.setPickUpDelay(1000);
    h.getLevel().addFreshEntity(far);
    h.assertTrue(CrystalFragments.boost(p) == 1.0, "a 8,5 blocos (fora do raio) nao conta");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void itemFrameFragmentCountsButAChestDoesNot(GameTestHelper h) {
    ServerPlayer p = playerAtCorner(h);
    double near = ArcaneConfig.CRYSTAL_FRAGMENT_NEAR_MULTIPLIER.get();
    h.setBlock(new BlockPos(5, 1, 3), Blocks.CHEST);
    Container chest = (Container) h.getBlockEntity(new BlockPos(5, 1, 3));
    chest.setItem(0, new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    h.assertTrue(CrystalFragments.boost(p) == 1.0, "fragmento dentro de um bau nao conta (container)");
    ItemFrame frame = new ItemFrame(h.getLevel(), h.absolutePos(new BlockPos(3, 1, 3)), Direction.NORTH);
    frame.setItem(new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    h.getLevel().addFreshEntity(frame);
    h.assertTrue(CrystalFragments.boost(p) == near, "fragmento numa moldura de item perto conta (x" + near + ")");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void exposureRisesWhileCarryingAndFallsFourTimesFasterWithoutResetting(GameTestHelper h) {
    ServerPlayer p = playerAtCorner(h);
    p.getInventory().add(new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    for (int i = 0; i < 300; i++) CrystalFragments.tick(p);
    h.assertTrue(Math.abs(CrystalFragments.exposure(p) - 300.0) < 1e-6, "300 s carregando: contador em " + CrystalFragments.exposure(p));
    h.assertTrue(p.hasEffect(MobEffects.WEAKNESS), "Fraqueza I aos 5 min de exposicao");
    double carry = ArcaneConfig.CRYSTAL_FRAGMENT_CARRY_MULTIPLIER.get();
    h.assertTrue(GrimoireAttachments.getMana(p).orElseThrow().fragmentMultiplier() == (float) carry,
        "a regeneracao de mana usa o multiplicador do fragmento");
    p.getInventory().clearContent();
    CrystalFragments.tick(p);
    h.assertTrue(Math.abs(CrystalFragments.exposure(p) - 296.0) < 1e-6,
        "sem fragmento desce 4 s por segundo, sem zerar (contador em " + CrystalFragments.exposure(p) + ")");
    for (int i = 0; i < 74; i++) CrystalFragments.tick(p);
    h.assertTrue(Math.abs(CrystalFragments.exposure(p)) < 1e-6, "em 75 s sem fragmento desce ate zero (contador em "
        + CrystalFragments.exposure(p) + ")");
    h.assertTrue(GrimoireAttachments.getMana(p).orElseThrow().fragmentMultiplier() == 1f,
        "sem fragmento a regeneracao volta ao normal");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void fifteenMinutesExposedStartsZoneOnePoisoning(GameTestHelper h) {
    ServerPlayer p = playerAtCorner(h);
    p.getInventory().add(new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    for (int i = 0; i < 899; i++) CrystalFragments.tick(p);
    h.assertTrue(!p.hasEffect(MobEffects.CONFUSION), "antes de 15 min nao ha envenenamento do fragmento");
    CrystalFragments.tick(p);
    h.assertTrue(p.hasEffect(MobEffects.CONFUSION), "aos 15 min o envenenamento de zona 1 comeca (confusao)");
    h.succeed();
  }
}
