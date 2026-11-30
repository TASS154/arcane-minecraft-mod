package com.arcane.discovery;

import com.arcane.grimoire.GlyphKnowledge;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.grimoire.GrimoireState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Descoberta de glifos (QA rodada 5, item 3). Um glifo so e descoberto pelas fontes da planilha
 * ({@code docs/PLANILHA_DESCOBERTA.md}): a armadilha que te atinge, o mago que conjura (se voce o ve ou e atingido),
 * o efeito que te atinge, e o efeito visual que voce ve atingir outro. Quem so estava por perto nao descobre.
 * Descoberta entra como IDENTIFICADO, sem recompensa mecanica. Experimentar na bancada NAO descobre nada.
 */
public final class DiscoveryService {
  private DiscoveryService() {}

  public static void learnMastered(ServerPlayer player, ResourceLocation glyph) {
    learn(player, glyph, GlyphKnowledge.MASTERED, "mastered");
  }

  public static void learnFromLoot(Player player, ResourceLocation glyph) {
    if (player instanceof ServerPlayer serverPlayer) {
      learn(serverPlayer, glyph, GlyphKnowledge.IDENTIFIED, "loot");
    }
  }

  /**
   * Experimento na bancada: so fica registrado. Antes, cada experimento empurrava um glifo qualquer ate IDENTIFICADO
   * (brecha: o cliente aprendia tudo mandando composicoes). Agora so as fontes da planilha descobrem.
   */
  public static void onExperiment(ServerPlayer player, List<ResourceLocation> glyphs) {
    // Propositalmente sem efeito no conhecimento.
  }

  /** O efeito atingiu este jogador (ele sofreu o glifo): descobre o glifo. Vale para veneno, trapaca, cura em si mesmo... */
  public static void onEffectHit(ServerPlayer victim, ResourceLocation glyph) {
    discover(victim, glyph, "hit");
  }

  /** O jogador viu o efeito visual (ex.: Petrificar) atingir outro dentro do campo de visao: descobre o glifo. */
  public static void onSeen(ServerPlayer viewer, ResourceLocation glyph) {
    discover(viewer, glyph, "seen");
  }

  /** Armadilha visivel (sem tinta invisivel) disparou sobre este jogador: descobre todos os glifos da armadilha. */
  public static void onTrapHit(ServerPlayer victim, com.arcane.inscription.Inscription inscription) {
    for (com.arcane.inscription.GlyphInstance instance : inscription.glyphs()) {
      discover(victim, instance.glyphId(), "trap");
    }
  }

  /** Um mago conjurou esta magia e o jogador a viu (ou foi atingido): descobre todos os glifos dela. */
  public static void onWitness(ServerPlayer player, com.arcane.inscription.Inscription inscription) {
    for (com.arcane.inscription.GlyphInstance instance : inscription.glyphs()) {
      discover(player, instance.glyphId(), "witness");
    }
  }

  /** Descobre o glifo como identificado, se ainda nao o conhece nesse nivel. Glifo que nao existe e ignorado. */
  private static void discover(ServerPlayer player, ResourceLocation glyph, String source) {
    if (com.arcane.glyph.GlyphRegistry.get(glyph).isEmpty()) return;
    GrimoireAttachments.get(player).ifPresent(grimoire -> {
      if (grimoire.knowsGlyph(glyph, GlyphKnowledge.IDENTIFIED)) return;
      grimoire.learnGlyph(glyph, GlyphKnowledge.IDENTIFIED);
      grimoire.logDiscovery(source + ":" + glyph);
      player.displayClientMessage(Component.translatable(
          "message.arcane.discovery.learn", Component.translatable(glyphKey(glyph)),
          Component.translatable("knowledge.arcane." + GlyphKnowledge.IDENTIFIED.name().toLowerCase())), false);
      playLearned(player);
      com.arcane.network.ArcaneSync.sync(player, true);
    });
  }

  private static void learn(ServerPlayer player, ResourceLocation glyph, GlyphKnowledge level, String source) {
    GrimoireAttachments.get(player).ifPresent(grimoire -> {
      grimoire.learnGlyph(glyph, level);
      grimoire.logDiscovery(source + ":" + glyph);
      player.displayClientMessage(Component.translatable(
          "message.arcane.discovery.learn", Component.translatable(glyphKey(glyph)),
          Component.translatable("knowledge.arcane." + level.name().toLowerCase())), false);
      playLearned(player);
    });
    com.arcane.network.ArcaneSync.sync(player, true);
  }

  public static String glyphKey(ResourceLocation glyph) {
    return "glyph." + glyph.getNamespace() + "." + glyph.getPath();
  }

  private static void playLearned(ServerPlayer player) {
    player.level().playSound(null, player.blockPosition(), com.arcane.registry.ModSounds.GLYPH_LEARNED.get(),
        net.minecraft.sounds.SoundSource.PLAYERS, 0.9f, 1.0f);
  }
}
