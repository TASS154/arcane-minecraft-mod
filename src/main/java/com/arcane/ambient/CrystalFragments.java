package com.arcane.ambient;

import com.arcane.config.ArcaneConfig;
import com.arcane.execution.EnvironmentalSnapshot;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;

/**
 * Fragmentos de cristal de mana (QA rodada 5, item 5).
 *
 * <ul>
 *   <li>Fragmento no inventario de quem carrega: regeneracao e poder x2 (config).</li>
 *   <li>Fragmento no chao ou em moldura de item a ate 8 blocos: regeneracao e poder x1,5 (config). Container nao conta.</li>
 *   <li>Contador de exposicao por jogador: sobe com o fragmento perto ou no inventario e desce 4x mais rapido. Nao zera
 *       sozinho. Chega a Fraqueza I, depois envenenamento de zona 1 e sobe uma zona por passo.</li>
 * </ul>
 *
 * <p>O contador e gravado nos dados persistentes do jogador. Os multiplicadores de poder entram na ambiente da
 * conjuracao ({@link #withBoost}); os de regeneracao entram no {@code ManaState} a cada segundo ({@link #tick}).
 */
public final class CrystalFragments {
  static final String EXPOSURE_KEY = "arcane_crystal_exposure";
  /** Duracao dos efeitos aplicados a cada segundo (um pouco maior que 1 s, para nao piscar). */
  private static final int EFFECT_TICKS = 60;

  private CrystalFragments() {}

  /** O jogador tem um fragmento direto no inventario (o inventario inclui armadura e mao secundaria). Container nao conta. */
  public static boolean carries(ServerPlayer player) {
    Inventory inv = player.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      if (inv.getItem(i).is(ModItems.MANA_CRYSTAL_FRAGMENT.get())) return true;
    }
    return false;
  }

  /** Ha um fragmento no chao ou numa moldura de item a ate {@code radius} blocos do jogador. */
  public static boolean nearby(ServerPlayer player, double radius) {
    var level = player.serverLevel();
    var box = player.getBoundingBox().inflate(radius);
    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box,
        e -> e.getItem().is(ModItems.MANA_CRYSTAL_FRAGMENT.get()))) {
      if (item.distanceTo(player) <= radius) return true;
    }
    for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, box,
        f -> f.getItem().is(ModItems.MANA_CRYSTAL_FRAGMENT.get()))) {
      if (frame.distanceTo(player) <= radius) return true;
    }
    return false;
  }

  /** Multiplicador de regeneracao e poder agora: 2 com o fragmento no inventario, 1,5 perto, 1 sem fragmento. */
  public static double boost(ServerPlayer player) {
    return CrystalExposure.boost(carries(player), nearby(player, ArcaneConfig.CRYSTAL_FRAGMENT_RADIUS.get()),
        ArcaneConfig.CRYSTAL_FRAGMENT_CARRY_MULTIPLIER.get(), ArcaneConfig.CRYSTAL_FRAGMENT_NEAR_MULTIPLIER.get());
  }

  /** Ambiente com o poder do fragmento (x boost) aplicado; sem fragmento, devolve o mesmo objeto. */
  public static EnvironmentalSnapshot withBoost(ServerPlayer player, EnvironmentalSnapshot environment) {
    double boost = boost(player);
    return boost > 1.0 ? environment.withPotency(environment.potencyMultiplier() * boost) : environment;
  }

  /** Ambiente de quem conjura: so jogadores recebem o poder do fragmento (NPCs e bonecos seguem o cristal). */
  public static EnvironmentalSnapshot forCaster(net.minecraft.world.entity.LivingEntity caster, EnvironmentalSnapshot environment) {
    return caster instanceof ServerPlayer player ? withBoost(player, environment) : environment;
  }

  /** Valor atual do contador de exposicao, em segundos. */
  public static double exposure(ServerPlayer player) {
    return player.getPersistentData().getDouble(EXPOSURE_KEY);
  }

  /** Chamado a cada segundo: regeneracao do fragmento, contador de exposicao e efeitos. */
  public static void tick(ServerPlayer player) {
    boolean carried = carries(player);
    boolean near = !carried && nearby(player, ArcaneConfig.CRYSTAL_FRAGMENT_RADIUS.get());
    double boost = CrystalExposure.boost(carried, near,
        ArcaneConfig.CRYSTAL_FRAGMENT_CARRY_MULTIPLIER.get(), ArcaneConfig.CRYSTAL_FRAGMENT_NEAR_MULTIPLIER.get());
    GrimoireAttachments.getMana(player).ifPresent(mana -> mana.setFragmentMultiplier((float) boost));

    double seconds = CrystalExposure.step(exposure(player), carried || near, 1.0,
        ArcaneConfig.CRYSTAL_EXPOSURE_FALL_RATE.get());
    player.getPersistentData().putDouble(EXPOSURE_KEY, seconds);

    if (CrystalExposure.weaknessDue(seconds, ArcaneConfig.CRYSTAL_EXPOSURE_WEAKNESS_SECONDS.get())) {
      player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EFFECT_TICKS, 0));
    }
    int zone = CrystalExposure.poisonZone(seconds, ArcaneConfig.CRYSTAL_EXPOSURE_POISON_SECONDS.get(),
        ArcaneConfig.CRYSTAL_EXPOSURE_ZONE_STEP_SECONDS.get());
    if (zone > 0) {
      ManaPoisoningService.apply(player, CrystalExposure.poisonRate(zone), zone);
    }
  }
}
