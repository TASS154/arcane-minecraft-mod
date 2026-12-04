package com.arcane.inscribing;

import com.arcane.execution.CastingService;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.inscription.InscriptionMetadata;
import com.arcane.inscription.InscriptionSourceKind;
import com.arcane.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Inscricoes escritas no mundo com a Pena Arcana.
 * Gatilhos do MVP:
 *   on_open  - bau: dispara quando alguem abre (InscribingHandler);
 *   on_touch - qualquer outro bloco: dispara quando uma criatura pisa nele.
 */
public final class InscribingService {
  public static final String TRIGGER_ON_OPEN = "on_open";
  public static final String TRIGGER_ON_TOUCH = "on_touch";
  /** Dispara quando o bloco recebe sinal de redstone (glifo Ativar por Sinal). */
  public static final String TRIGGER_ON_SIGNAL = "on_signal";
  /** Dispara quando uma criatura chega perto do bloco (glifo Ativar por Proximidade). */
  public static final String TRIGGER_ON_NEAR = "on_near";
  /** Distancia, em blocos, do gatilho de proximidade. */
  public static final double NEAR_RANGE = 2.5;
  private static final Map<ServerLevel, java.util.Set<BlockPos>> POWERED = new WeakHashMap<>();
  /** Intervalo minimo entre dois disparos do mesmo bloco por toque (provisorio). */
  public static final int TOUCH_COOLDOWN_TICKS = 40;

  private static final Map<ServerLevel, Map<BlockPos, Long>> LAST_TRIGGER = new WeakHashMap<>();

  private InscribingService() {}

  public static boolean inscribe(ServerLevel level, Player player, BlockPos pos, List<GlyphInstance> glyphs,
                                 ResourceLocation ink, String trigger) {
    return inscribe(level, player, pos, glyphs, ink, trigger, "");
  }

  public static boolean inscribe(ServerLevel level, Player player, BlockPos pos, List<GlyphInstance> glyphs,
                                 ResourceLocation ink, String trigger, String name) {
    return inscribe(level, player, pos, glyphs, ink, trigger, name, net.minecraft.core.Direction.UP);
  }

  public static boolean inscribe(ServerLevel level, Player player, BlockPos pos, List<GlyphInstance> glyphs,
                                 ResourceLocation ink, String trigger, String name, net.minecraft.core.Direction face) {
    if (!PenRegistry.canWriteOnBlock(player, pos, level)) return false;
    Inscription inscription = new Inscription(new ArrayList<>(glyphs), new InscriptionMetadata(
        name, ink, net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem()), com.arcane.execution.PrecisionSnapshot.FIELD_POWER,
        Optional.of(player.getUUID()), level.getGameTime(), InscriptionSourceKind.WORLD));
    WorldInscriptionIndex.get(level).put(new InscriptionAnchor(pos, inscription, trigger, ink, face));
    if (InkRegistry.isBloodInk(ink)) {
      player.hurt(player.damageSources().magic(), 2f);
    }
    level.playSound(null, pos, com.arcane.registry.ModSounds.PEN_STROKE.get(),
        net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.0f);
    level.sendParticles(ModParticles.ARCANE_SPARK.get(),
        pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 10, 0.3, 0.02, 0.3, 0.0);
    return true;
  }

  private static final Map<java.util.UUID, Integer> SENT = new HashMap<>();

  /** Envia ao jogador os desenhos de inscricao por perto (so quando mudam, ou a cada 10 s). */
  public static void syncDecals(net.minecraft.server.level.ServerPlayer player) {
    ServerLevel level = player.serverLevel();
    WorldInscriptionIndex index = WorldInscriptionIndex.get(level);
    List<com.arcane.network.packet.S2CInscriptionDecalsPacket.Decal> list = new ArrayList<>();
    int cx = player.blockPosition().getX() >> 4, cz = player.blockPosition().getZ() >> 4;
    for (int dx = -4; dx <= 4; dx++) {
      for (int dz = -4; dz <= 4; dz++) {
        for (BlockPos pos : index.getInChunk(cx + dx, cz + dz)) {
          index.get(pos).ifPresent(a -> {
            if (InkRegistry.isInvisible(a.ink()) || list.size() >= 400) return;
            List<ResourceLocation> glyphs = new ArrayList<>();
            for (GlyphInstance g : a.inscription().glyphs()) glyphs.add(g.glyphId());
            int color = index.dormantUntil(a.pos(), a.face()) != null ? 0x505860 : switch (InkRegistry.base(a.ink())) {
              case "permanent" -> 0xE8C060;
              case "blood" -> 0xC02020;
              case "prismatic" -> 0xE080FF;
              case "core" -> 0xFFE070;
              default -> 0x6AE0F0;
            };
            list.add(new com.arcane.network.packet.S2CInscriptionDecalsPacket.Decal(pos, a.face(), glyphs, color));
          });
        }
      }
    }
    int hash = list.hashCode() * 31 + (int) (level.getGameTime() / 200);
    Integer last = SENT.get(player.getUUID());
    if (last != null && last == hash) return;
    SENT.put(player.getUUID(), hash);
    com.arcane.network.ModNetwork.sendToPlayer(player, new com.arcane.network.packet.S2CInscriptionDecalsPacket(list));
  }

  public static void forgetDecals(java.util.UUID player) { SENT.remove(player); }

  public enum Dissolve { NOTHING, ERASED, PERMANENT_REMAINS }

  /**
   * Po solvente: apaga TODOS os desenhos do bloco de uma vez, menos os feitos so com tinta permanente (esses ficam).
   */
  public static Dissolve dissolve(ServerLevel level, BlockPos pos) {
    WorldInscriptionIndex index = WorldInscriptionIndex.get(level);
    List<InscriptionAnchor> here = index.at(pos);
    if (here.isEmpty()) return Dissolve.NOTHING;
    boolean left = false, removed = false;
    for (InscriptionAnchor a : here) {
      if (InkRegistry.isErasable(a.ink())) {
        index.remove(pos, a.face());
        removed = true;
      } else {
        left = true;
      }
    }
    if (removed) {
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
          pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.0);
    }
    return left ? Dissolve.PERMANENT_REMAINS : (removed ? Dissolve.ERASED : Dissolve.NOTHING);
  }

  public static boolean erase(ServerLevel level, BlockPos pos) {
    boolean removed = WorldInscriptionIndex.get(level).remove(pos).isPresent();
    if (removed) {
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
          pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 8, 0.3, 0.02, 0.3, 0.0);
    }
    Map<BlockPos, Long> cooldowns = LAST_TRIGGER.get(level);
    if (cooldowns != null) cooldowns.remove(pos);
    return removed;
  }

  /** Chamado a cada 10 ticks: dispara gatilhos de toque e mostra as inscricoes visiveis. */
  public static void tickWorld(ServerLevel level, boolean showParticles) {
    WorldInscriptionIndex index = WorldInscriptionIndex.get(level);
    if (index.isEmpty()) return;
    long now = level.getGameTime();
    Map<BlockPos, Long> cooldowns = LAST_TRIGGER.computeIfAbsent(level, l -> new HashMap<>());

    for (InscriptionAnchor anchor : List.copyOf(index.all())) {
      BlockPos pos = anchor.pos();
      if (!level.isLoaded(pos)) continue;
      boolean immortalAir = PenRegistry.isAirDrawing(anchor) && com.arcane.config.ArcaneConfig.AIR_DRAWINGS_NEVER_FADE.get();
      if (!immortalAir && InkRegistry.expired(anchor.ink(), anchor.inscription().metadata().created(), now)) {
        index.remove(pos, anchor.face());
        continue;
      }
      if (index.isDormant(anchor, now)) continue; // desarmado pelo Dissipar

      if (TRIGGER_ON_SIGNAL.equals(anchor.triggerType())) {
        java.util.Set<BlockPos> powered = POWERED.computeIfAbsent(level, l -> new java.util.HashSet<>());
        boolean on = level.hasNeighborSignal(pos);
        if (!on) { powered.remove(pos); continue; }
        if (!powered.add(pos)) continue; // so na subida do sinal
        // A criatura mais perto (ate 6 blocos) e a origem, como no gatilho de toque.
        LivingEntity near = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(6.0), e -> e.isAlive() && !e.isSpectator())
            .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5))).orElse(null);
        if (near != null) {
          CastingService.tryCast(near, anchor.inscription(), level);
          com.arcane.discovery.DiscoveryHooks.trapTriggered(near, anchor.inscription(), anchor.ink());
          consumeUnlessPersistent(index, anchor);
        }
        continue;
      }
      if (TRIGGER_ON_NEAR.equals(anchor.triggerType())) {
        Long lastNear = cooldowns.get(pos);
        if (lastNear != null && now - lastNear < TOUCH_COOLDOWN_TICKS) continue;
        List<LivingEntity> close = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(NEAR_RANGE),
            e -> e.isAlive() && !e.isSpectator());
        if (close.isEmpty()) continue;
        cooldowns.put(pos, now);
        CastingService.tryCast(close.get(0), anchor.inscription(), level);
        com.arcane.discovery.DiscoveryHooks.trapTriggered(close.get(0), anchor.inscription(), anchor.ink());
        consumeUnlessPersistent(index, anchor);
        continue;
      }
      if (!TRIGGER_ON_TOUCH.equals(anchor.triggerType())) continue;
      Long last = cooldowns.get(pos);
      if (last != null && now - last < TOUCH_COOLDOWN_TICKS) continue;
      AABB top = new AABB(pos.getX(), pos.getY() + 0.9, pos.getZ(), pos.getX() + 1, pos.getY() + 1.6, pos.getZ() + 1);
      List<LivingEntity> touching = level.getEntitiesOfClass(LivingEntity.class, top,
          e -> e.isAlive() && !e.isSpectator() && e.onGround());
      if (touching.isEmpty()) continue;
      cooldowns.put(pos, now);
      // A criatura que pisa e o alvo/origem: Eu + Dano numa pedra vira armadilha.
      CastingService.tryCast(touching.get(0), anchor.inscription(), level);
      com.arcane.discovery.DiscoveryHooks.trapTriggered(touching.get(0), anchor.inscription(), anchor.ink());
      consumeUnlessPersistent(index, anchor);
    }
  }

  /**
   * Dissipar sobre o bloco (ou o ponto no ar, para desenhos da Caneta de Fenix): desenhos com Persistencia ficam
   * desarmados por {@code ticks} e depois voltam; os sem Persistencia somem. Qualquer tinta (o desenho sem Persistencia
   * e de uso unico, entao nao concorre com o po solvente, que continua sendo o unico jeito de apagar de vez um desenho
   * com Persistencia). Devolve quantos desenhos foram afetados.
   */
  public static int dispel(ServerLevel level, BlockPos pos, long now, int ticks) {
    WorldInscriptionIndex index = WorldInscriptionIndex.get(level);
    int n = 0;
    for (InscriptionAnchor a : index.at(pos)) {
      if (com.arcane.execution.Traces.has(a.inscription(), "persistence")) {
        index.disarm(pos, a.face(), now + ticks);
      } else {
        index.remove(pos, a.face());
      }
      n++;
    }
    if (n > 0) {
      Map<BlockPos, Long> cooldowns = LAST_TRIGGER.get(level);
      if (cooldowns != null) cooldowns.remove(pos);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,
          pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.02);
    }
    return n;
  }

  /** O desenho se desfaz ao disparar, a menos que leve o glifo Persistencia. */
  private static void consumeUnlessPersistent(WorldInscriptionIndex index, InscriptionAnchor anchor) {
    if (!com.arcane.execution.Traces.has(anchor.inscription(), "persistence")) index.remove(anchor.pos(), anchor.face());
  }
}
