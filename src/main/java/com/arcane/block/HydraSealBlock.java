package com.arcane.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Selo do ritual que prende a Hidra. Fica no alto dos pilares da camara; enquanto sobrar um, a Hidra dorme e nao
 * pode ser ferida. Quebrar o ultimo selo (picareta, magia, explosao de jogador) a desperta. Nao solta nada.
 *
 * <p>Portao (QA rodada 2 item 3): enquanto o primeiro Guardiao de Ruina nao cair, o selo nao pode ser minerado. Depois
 * da onda, a propriedade {@link #OPEN} vira verdadeira e o selo pode ser quebrado com a dureza de sempre (12, "vida"
 * provisoria). A propriedade vai no estado do bloco para o cliente mostrar a mesma coisa. Explosoes continuam sem
 * quebrar selos (resistencia de explosao inalterada).
 */
public class HydraSealBlock extends Block {
  /** Selo liberado pela onda do Guardiao: pode ser quebrado. */
  public static final BooleanProperty OPEN = BooleanProperty.create("open");

  public HydraSealBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(OPEN, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(OPEN);
  }

  /**
   * Fechado: a mineracao nao avanca nunca (progresso zero, no servidor e no cliente). Aberto: a mineracao de sempre.
   * A dureza ({@code getDestroySpeed}) fica a mesma nos dois casos: 1.20.1 nao deixa o Block mudar a dureza por estado.
   */
  @Override
  public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return state.getValue(OPEN) ? super.getDestroyProgress(state, player, level, pos) : 0f;
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
    super.onRemove(state, level, pos, newState, moving);
    if (!state.is(newState.getBlock()) && level instanceof ServerLevel sl) com.arcane.world.HydraLairs.onSealBroken(sl, pos);
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    // fumaca de almas subindo e faiscas caindo para dentro da camara
    level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4, pos.getY() + 0.9,
        pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4, 0, 0.03, 0);
    if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.CRIMSON_SPORE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0, 0);
  }
}
