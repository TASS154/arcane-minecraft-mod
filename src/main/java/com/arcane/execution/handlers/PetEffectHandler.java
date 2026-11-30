package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

/**
 * Carinho (rodada 5 de QA): cura de corações só em animais. Jogadores e criaturas hostis não são afetados.
 * A quantidade ({@code amount}, em HP; 4 = 2 corações) é provisória e vem do glifo.
 */
public class PetEffectHandler implements EffectHandler {
    @Override
    public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
        float amount = (float) context.amplify(call.parameters().getOrDefault("amount", 4.0), call.magnitudeKeys(), "amount");
        for (Entity entity : targets.entities()) {
            if (entity instanceof Animal animal && animal.isAlive()) {
                animal.heal(amount);
                context.level().sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + animal.getBbHeight() + 0.2, animal.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
            }
        }
    }
}
