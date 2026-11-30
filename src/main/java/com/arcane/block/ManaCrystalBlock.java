package com.arcane.block;

import com.arcane.ambient.CrystalExposure;
import com.arcane.config.ArcaneConfig;
import com.arcane.registry.ModItems;
import com.arcane.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public class ManaCrystalBlock extends Block {
  private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 15, 15);
  /** Cristal que veio de Toque de Seda: perde zonas (config crystalSilkZoneLoss) e nao solta fragmento. */
  public static final BooleanProperty SILK = BooleanProperty.create("silk");
  /** Marca no item (NBT) que o cristal foi tirado com Toque de Seda; ao ser colocado, vira o estado SILK. */
  public static final String SILK_TAG = "arcane_silk";

  public ManaCrystalBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(SILK, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(SILK);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(SILK, isSilkStack(context.getItemInHand()));
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  /**
   * Quebra: com Toque de Seda sai o cristal inteiro (marcado como Toque de Seda); sem ele saem os cacos de ametista da
   * tabela de loot e, com a chance de config, um fragmento de cristal.
   */
  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
    if (tool != null && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
      List<ItemStack> silk = new ArrayList<>();
      silk.add(silkStack());
      return silk;
    }
    List<ItemStack> drops = new ArrayList<>(super.getDrops(state, builder));
    if (dropsFragment(builder.getLevel().getRandom().nextDouble())) {
      drops.add(new ItemStack(ModItems.MANA_CRYSTAL_FRAGMENT.get()));
    }
    return drops;
  }

  /** Sorteio do fragmento para um valor de [0, 1) (chance em config, 20% aprovado). */
  public static boolean dropsFragment(double roll) {
    return CrystalExposure.dropsFragment(roll, ArcaneConfig.CRYSTAL_FRAGMENT_CHANCE.get());
  }

  /** Cristal de mana marcado como Toque de Seda, pronto para cair ou ser entregue. */
  public static ItemStack silkStack() {
    ItemStack stack = new ItemStack(ModItems.MANA_CRYSTAL.get());
    stack.getOrCreateTag().putBoolean(SILK_TAG, true);
    return stack;
  }

  public static boolean isSilkStack(ItemStack stack) {
    return stack.hasTag() && stack.getTag().getBoolean(SILK_TAG);
  }

  /** Particulas ambiente: a zona de mana fica visivel sem precisar de HUD. */
  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (random.nextInt(3) != 0) return;
    double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.6;
    double y = pos.getY() + 0.3 + random.nextDouble() * 1.2;
    double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.6;
    level.addParticle(ModParticles.ARCANE_SPARK.get(), x, y, z, 0.0, 0.015 + random.nextDouble() * 0.02, 0.0);
  }

  public static boolean isCrystal(BlockState state) {
    return state.getBlock() instanceof ManaCrystalBlock;
  }

  /** Cristal veio de Toque de Seda (estado SILK). */
  public static boolean isSilk(BlockState state) {
    return isCrystal(state) && state.getValue(SILK);
  }
}
