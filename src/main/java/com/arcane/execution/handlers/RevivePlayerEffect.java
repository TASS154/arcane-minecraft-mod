package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.PlayerDeaths;
import com.arcane.execution.TargetList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;
import java.util.UUID;

/**
 * Reanimar Jogador (QA rodada 5, item 6): traz de volta um JOGADOR que morreu ha pouco, perto do conjurador. Uma vez por
 * morte. O conjurador paga metade da vida restante, e o jogador volta no ponto da morte com metade da vida (ver
 * {@link PlayerDeaths}). Exige uma Potencia na mesma magia: sem o parametro {@code power_gate}, nada acontece.
 * Criaturas nao entram aqui (para elas existe o Reanimar Aliado).
 */
public class RevivePlayerEffect implements EffectHandler {

  @Override
  public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
    LivingEntity caster = context.caster();
    if (call.parameters().getOrDefault("power_gate", 0.0) <= 0.0) {
      say(caster, "message.arcane.revive.needs_power");
      return;
    }
    double radius = call.parameters().getOrDefault("radius", 16.0);
    Optional<UUID> dead = PlayerDeaths.revivable(context.level(), caster.position(), radius, context.level().getGameTime());
    if (dead.isEmpty() || !PlayerDeaths.markPending(dead.get())) {
      say(caster, "message.arcane.revive.none");
      return;
    }
    caster.setHealth(caster.getHealth() / 2.0f);
    say(caster, "message.arcane.revive.done");
  }

  private static void say(LivingEntity who, String key) {
    if (who instanceof Player player) player.displayClientMessage(Component.translatable(key), true);
  }
}
