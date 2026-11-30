package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.config.ArcaneConfig;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import com.arcane.execution.Targeting;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Corte: dano FISICO (a armadura reduz, diferente do Dano, que e magico e ignora armadura), num UNICO alvo
 * (QA rodada 5, item 7): sem area e sem cadeia. O dano soma {@code cutArmorBonusPerPoint} por ponto de armadura do
 * alvo e escala com a vida restante dele, com piso {@code cutHealthFloor}. Tosquia ovelhas prontas e, em blocos,
 * corta uma folha, teia ou planta na hora.
 */
public class CutEffectHandler implements EffectHandler {

  @Override
  public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
    float amount = (float) context.amplify(call.parameters().getOrDefault("amount", 3.0), call.magnitudeKeys(), "amount");
    DamageSource source = context.caster() instanceof Player p
        ? context.level().damageSources().playerAttack(p)
        : context.level().damageSources().mobAttack(context.caster());
    Entity victim = targets.entities().isEmpty() ? null : targets.entities().get(0);
    if (victim != null) {
      if (victim instanceof Shearable shearable && shearable.readyForShearing() && Targeting.mayAlterWorld(context)) {
        shearable.shear(SoundSource.PLAYERS);
        return;
      }
      float dealt = amount;
      if (victim instanceof LivingEntity living) {
        dealt = scaledDamage(amount, living.getArmorValue(), living.getHealth(), living.getMaxHealth(),
            ArcaneConfig.CUT_ARMOR_BONUS_PER_POINT.get(), ArcaneConfig.CUT_HEALTH_FLOOR.get());
      }
      victim.hurt(source, dealt);
      return;
    }
    if (!Targeting.mayBreakBlocks(context) || targets.blocks().isEmpty()) return;
    TargetList.BlockTarget block = targets.blocks().get(0);
    BlockState state = context.level().getBlockState(block.pos());
    if (state.is(BlockTags.SWORD_EFFICIENT) || state.is(Blocks.COBWEB)) {
      com.arcane.restore.BlockJournal.destroy(context.level(), block.pos(), context.caster());
    }
  }

  /**
   * Dano final do Corte: {@code base x (1 + bonus x armadura) x parcela da vida}, com a parcela entre o piso e 1.
   * Puro (sem config), para o teste de unidade.
   */
  public static float scaledDamage(float base, int armorPoints, float health, float maxHealth,
                                   double bonusPerArmorPoint, double healthFloor) {
    double share = maxHealth <= 0f ? 1.0 : Math.max(healthFloor, Math.min(1.0, health / maxHealth));
    return (float) (base * (1.0 + bonusPerArmorPoint * Math.max(0, armorPoints)) * share);
  }
}
