package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

/**
 * Carinho: so mostra coracoes sobre os animais, sem curar (teste em jogo de 30 nov; antes curava 4 HP). Jogadores e
 * criaturas hostis nao sao afetados.
 */
public class PetEffectHandler implements EffectHandler {
    /** Coracoes por animal (visual). */
    private static final int HEARTS = 5;

    @Override
    public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
        for (Entity entity : targets.entities()) {
            if (entity instanceof Animal animal && animal.isAlive()) {
                context.level().sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + animal.getBbHeight() + 0.2, animal.getZ(), HEARTS, 0.3, 0.2, 0.3, 0.0);
            }
        }
    }
}
