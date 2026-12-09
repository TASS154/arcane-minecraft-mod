package com.arcane.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sombra Brincalhona: o servidor manda UM pacote por ativacao (nada por tick) e o cliente desenha o bichinho que pula ao
 * redor da entidade {@code entityId} por {@code ticks} ticks, na cor {@code rgb} (do elemento da magia). Nao existe
 * entidade no servidor. Vai a quem rastreia o alvo e ao proprio alvo ({@code TRACKING_ENTITY_AND_SELF}).
 */
public record S2CPlayfulShadowPacket(int entityId, int ticks, int rgb) {
  /** Duracao maxima aceita (a mesma do teto do glifo, 2 min). */
  public static final int MAX_TICKS = 2400;

  public S2CPlayfulShadowPacket {
    ticks = Math.max(1, Math.min(MAX_TICKS, ticks));
  }

  public static void encode(S2CPlayfulShadowPacket p, FriendlyByteBuf buf) {
    buf.writeVarInt(p.entityId);
    buf.writeVarInt(p.ticks);
    buf.writeInt(p.rgb);
  }

  public static S2CPlayfulShadowPacket decode(FriendlyByteBuf buf) {
    return new S2CPlayfulShadowPacket(buf.readVarInt(), buf.readVarInt(), buf.readInt());
  }

  public static void handle(S2CPlayfulShadowPacket p, Supplier<NetworkEvent.Context> ctx) {
    ctx.get().enqueueWork(() -> onClient(p));
    ctx.get().setPacketHandled(true);
  }

  @OnlyIn(Dist.CLIENT)
  private static void onClient(S2CPlayfulShadowPacket p) {
    com.arcane.client.render.PlayfulShadowRenderer.start(p);
  }
}
