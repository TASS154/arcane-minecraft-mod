package com.arcane.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Rastejador de Pedra: guardiao novo (modelo e animacoes do Blockbench: idle, walk, charge, attack, burrow, death). Comportamento
 * BASICO: persegue e morde o jogador. Nao nasce sozinho: so pelo comando {@code /arcane crawler}. A animacao de enterrar (burrow)
 * toca quando ele esta "enterrado" (estado sincronizado); nenhuma regra usa isso ainda (lacuna registrada em PENDENTE_HUMANO).
 */
public class StoneCrawlerEntity extends Monster {
  private static final EntityDataAccessor<Integer> BURROW = SynchedEntityData.defineId(StoneCrawlerEntity.class, EntityDataSerializers.INT);

  public StoneCrawlerEntity(EntityType<? extends StoneCrawlerEntity> type, Level level) {
    super(type, level);
    xpReward = StoneCrawlers.XP;
  }

  public static AttributeSupplier.Builder createAttributes() {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, StoneCrawlers.HEALTH)
        .add(Attributes.ATTACK_DAMAGE, StoneCrawlers.ATTACK)
        .add(Attributes.MOVEMENT_SPEED, StoneCrawlers.SPEED)
        .add(Attributes.ARMOR, StoneCrawlers.ARMOR)
        .add(Attributes.FOLLOW_RANGE, StoneCrawlers.FOLLOW_RANGE);
  }

  @Override
  protected void defineSynchedData() {
    super.defineSynchedData();
    entityData.define(BURROW, 0);
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
    goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
    goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
    goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
    targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  /** Ticks desde que entrou na terra (0 = na superficie). */
  public int burrowTicks() { return entityData.get(BURROW); }

  public boolean burrowed() { return burrowTicks() > 0; }

  public void setBurrowTicks(int ticks) { entityData.set(BURROW, Math.max(0, ticks)); }

  @Override
  public boolean removeWhenFarAway(double distance) { return false; }
}
