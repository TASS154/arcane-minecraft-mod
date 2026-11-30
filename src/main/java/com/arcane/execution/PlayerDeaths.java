package com.arcane.execution;

import com.arcane.ArcaneMod;
import com.arcane.config.ArcaneConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mortes de jogadores que o Reanimar Jogador ainda pode desfazer (QA rodada 5, item 6).
 *
 * Um jogador que morreu fica registrado ate clicar em "renascer". Enquanto isso, um conjurador perto do ponto da morte
 * (dentro da janela {@code reviveWindowSeconds}) pode marcar a morte como "pendente" (uma vez por morte). Quando o
 * jogador renasce, volta ao ponto da morte com {@code reviveHealthShare} da vida maxima. Depois de renascer sem pendencia,
 * o registro some. Nada disto e persistido: a janela e curta e um reinicio do servidor apenas cancela o feitico.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID)
public final class PlayerDeaths {

  /** Uma morte: onde e quando aconteceu e se ja foi marcada para ser desfeita. */
  public record Death(UUID player, ResourceKey<Level> dimension, Vec3 pos, long time, boolean pending) {
    Death pendingCopy() { return new Death(player, dimension, pos, time, true); }
  }

  private static final Map<UUID, Death> DEATHS = new ConcurrentHashMap<>();

  private PlayerDeaths() {}

  @SubscribeEvent
  public static void onDeath(LivingDeathEvent event) {
    if (!(event.getEntity() instanceof ServerPlayer player)) return;
    DEATHS.put(player.getUUID(), new Death(player.getUUID(), player.level().dimension(), player.position(),
        player.level().getGameTime(), false));
  }

  @SubscribeEvent
  public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
    if (!(event.getEntity() instanceof ServerPlayer player)) return;
    Death death = DEATHS.remove(player.getUUID());
    if (death == null || !death.pending()) return;
    ServerLevel level = player.getServer() == null ? null : player.getServer().getLevel(death.dimension());
    if (level == null) return;
    player.teleportTo(level, death.pos().x, death.pos().y, death.pos().z, player.getYRot(), player.getXRot());
    player.setHealth(Math.max(1.0f, player.getMaxHealth() * (float) ArcaneConfig.REVIVE_HEALTH_SHARE.get().doubleValue()));
    player.displayClientMessage(Component.translatable("message.arcane.revive.back"), false);
  }

  /** Morte ainda desfazivel mais recente, no mesmo mundo, dentro do raio e da janela, sem pendencia. */
  public static Optional<UUID> revivable(ServerLevel level, Vec3 near, double radius, long now) {
    long windowTicks = ArcaneConfig.REVIVE_WINDOW_SECONDS.get() * 20L;
    Death best = null;
    for (Death death : DEATHS.values()) {
      if (death.pending() || !death.dimension().equals(level.dimension())) continue;
      if (now - death.time() > windowTicks || death.pos().distanceTo(near) > radius) continue;
      if (best == null || death.time() > best.time()) best = death;
    }
    return best == null ? Optional.empty() : Optional.of(best.player());
  }

  /** Marca a morte para ser desfeita ao renascer. Uma morte so pode ser desfeita uma vez. */
  public static boolean markPending(UUID player) {
    Death death = DEATHS.get(player);
    if (death == null || death.pending()) return false;
    DEATHS.put(player, death.pendingCopy());
    return true;
  }

  public static boolean awaitingRespawn(UUID player) { return DEATHS.containsKey(player); }

  public static boolean pending(UUID player) {
    Death death = DEATHS.get(player);
    return death != null && death.pending();
  }

  /** Testes e reinicio: esquece todas as mortes registradas. */
  public static void clearAll() { DEATHS.clear(); }
}
