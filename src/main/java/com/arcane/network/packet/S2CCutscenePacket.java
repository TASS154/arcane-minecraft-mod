package com.arcane.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Inicio da cutscene de um glifo original, so para o conjurador (revamp visual, F7): o id do glifo e a duracao em ticks, de 1
 * a {@link #MAX_TICKS} (2,5 s). O cliente decide o enquadramento ({@code CutsceneDirector}) e ainda respeita a opcao
 * {@code cutscenes} do jogador.
 */
public record S2CCutscenePacket(ResourceLocation glyph, int ticks) {
  /** Teto da duracao: 2,5 s a 20 ticks por segundo. */
  public static final int MAX_TICKS = 50;

  public S2CCutscenePacket {
    ticks = Math.max(1, Math.min(MAX_TICKS, ticks));
  }

  public static void encode(S2CCutscenePacket p, FriendlyByteBuf buf) {
    buf.writeResourceLocation(p.glyph);
    buf.writeVarInt(p.ticks);
  }

  public static S2CCutscenePacket decode(FriendlyByteBuf buf) {
    return new S2CCutscenePacket(buf.readResourceLocation(), buf.readVarInt());
  }

  public static void handle(S2CCutscenePacket p, Supplier<NetworkEvent.Context> ctx) {
    ctx.get().enqueueWork(() -> onClient(p));
    ctx.get().setPacketHandled(true);
  }

  @OnlyIn(Dist.CLIENT)
  private static void onClient(S2CCutscenePacket p) {
    com.arcane.client.CutsceneDirector.start(p.glyph(), p.ticks());
  }
}
