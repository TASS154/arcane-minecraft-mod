package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import com.arcane.execution.Targeting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

public class ThunderEffectHandler implements EffectHandler {
  private static final int MAX_STRIKES = 3;

  @Override
  public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
    int strikes = 0;
    for (Vec3 pos : Targeting.positions(targets)) {
      if (strikes++ >= MAX_STRIKES) break;
      LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(context.level());
      if (bolt == null) continue;
      // As posicoes miram o centro do corpo; o raio cai no chao, abaixo dele.
      bolt.moveTo(pos.x, Math.floor(pos.y), pos.z);
      if (context.caster() instanceof ServerPlayer player) bolt.setCause(player);
      bolt.getPersistentData().putUUID(com.arcane.execution.SpellImmunity.BOLT_TAG, context.caster().getUUID());
      context.level().addFreshEntity(bolt);
      // Um Condutor perto pode ter desviado o raio: o impacto vale onde ele caiu de fato.
      Vec3 hit = bolt.position();
      // Molhado (ou na chuva) conduz melhor: as regras de interacao somam dano de raio a quem esta no impacto.
      var source = com.arcane.execution.Pierce.spell(context.level(), context.caster());
      for (var e : context.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
          new net.minecraft.world.phys.AABB(hit, hit).inflate(3.0), x -> x.isAlive() && x != context.caster())) {
        double extra = com.arcane.execution.ElementInteractions.damageMultiplier(context.level(), com.arcane.execution.SpellElement.STORM, e) - 1.0;
        if (extra > 0.01) e.hurt(source, (float) (5.0 * extra));
      }
      context.level().sendParticles(com.arcane.registry.ModParticles.ARCANE_BOLT_STRIKE.get(), hit.x, Math.floor(hit.y) + 2.0, hit.z, 1, 0.0, 0.0, 0.0, 0.0);
    }
  }
}
