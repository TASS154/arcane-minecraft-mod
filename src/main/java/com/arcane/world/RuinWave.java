package com.arcane.world;

import com.arcane.config.ArcaneConfig;
import com.arcane.network.ModNetwork;
import com.arcane.network.packet.S2CShapeFxPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Onda de choque do primeiro Guardiao de Ruina morto (QA rodada 2 item 3, aprovado): sai dele, com o texto "O arcano do
 * mundo foi desbalanceado" para quem esta no raio, e varre os covis das Hidras (so visual). Nao causa dano a jogador. O
 * efeito de liberacao e abrir o portao da Hidra ({@link HydraLairs#openGate}): os selos viram quebraveis.
 */
public final class RuinWave {
  /** Chave do texto da onda (pt_br: "O arcano do mundo foi desbalanceado"). */
  public static final String MESSAGE_KEY = "message.arcane.ruin_wave";
  /** Cor da onda (roxo, a mesma familia dos selos da Hidra). */
  static final int RGB = 0xB040FF;
  /** Duracao visual da onda, em ticks. */
  static final int TICKS = 30;

  private RuinWave() {}

  /**
   * Morte de um Guardiao de Ruina. So o primeiro do mundo conta: se o portao ja estava aberto, nao faz nada.
   *
   * @return quantos jogadores leram o texto (0 se o portao ja estava aberto)
   */
  public static int onGuardianSlain(ServerLevel level, Vec3 at) {
    ServerLevel overworld = level.getServer().overworld();
    if (HydraLairs.gateOpen(overworld)) return 0;
    double radius = ArcaneConfig.RUIN_WAVE_RADIUS.get();
    HydraLairs.openGate(overworld);
    ModNetwork.sendShape(level, S2CShapeFxPacket.ORIGINAL, at, Vec3.ZERO, (float) radius, RGB, S2CShapeFxPacket.FX_SHOCKWAVE, TICKS);
    level.playSound(null, BlockPos.containing(at), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 3f, 0.5f);
    // varre os covis: quem esta perto de um deles ve a onda passar (so visual; nenhum dano)
    for (HydraLairs.Lair lair : HydraLairs.get(overworld).lairs()) {
      if (!lair.built) continue;
      Vec3 c = Vec3.atCenterOf(lair.centre).add(0, 2, 0);
      ModNetwork.sendShape(overworld, S2CShapeFxPacket.ORIGINAL, c, Vec3.ZERO, (float) HydraLairs.chamberRadius(1), RGB,
          S2CShapeFxPacket.FX_SHOCKWAVE, TICKS);
    }
    int reached = 0;
    for (ServerPlayer p : level.players()) {
      if (p.position().distanceTo(at) <= radius) {
        p.displayClientMessage(Component.translatable(MESSAGE_KEY).withStyle(ChatFormatting.DARK_PURPLE), false);
        reached++;
      }
    }
    return reached;
  }
}
