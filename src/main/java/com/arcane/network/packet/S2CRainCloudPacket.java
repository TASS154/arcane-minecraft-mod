package com.arcane.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Nuvem da forma Chuva: o servidor manda so o inicio e o fim (a mecanica nao muda); o cliente desenha a nuvem e gera as
 * gotas sozinho ({@code RainCloudRenderer}), sem custo de rede por gota. {@code id} liga o fim ao inicio.
 * No inicio, {@code center} e o chao no meio do circulo, {@code cloudHeight} a altura da nuvem acima dele (blocos),
 * {@code radius} o raio, {@code ticks} a duracao e {@code rgb}/{@code element} a cor e o elemento. No fim, so o {@code id} vale.
 */
public record S2CRainCloudPacket(boolean start, int id, Vec3 center, float cloudHeight, float radius, int ticks, int rgb, int element) {
  /** Duracao maxima aceita no cliente (a zona mais longa e de 60 s). */
  public static final int MAX_TICKS = 1300;

  public static S2CRainCloudPacket start(int id, Vec3 center, float cloudHeight, float radius, int ticks, int rgb, int element) {
    return new S2CRainCloudPacket(true, id, center, cloudHeight, radius, ticks, rgb, element);
  }

  public static S2CRainCloudPacket end(int id) {
    return new S2CRainCloudPacket(false, id, Vec3.ZERO, 0f, 0f, 0, 0, 0);
  }

  public static void encode(S2CRainCloudPacket p, FriendlyByteBuf buf) {
    buf.writeBoolean(p.start);
    buf.writeInt(p.id);
    if (!p.start) return;
    buf.writeDouble(p.center.x).writeDouble(p.center.y).writeDouble(p.center.z);
    buf.writeFloat(p.cloudHeight).writeFloat(p.radius);
    buf.writeVarInt(p.ticks);
    buf.writeInt(p.rgb);
    buf.writeVarInt(p.element);
  }

  public static S2CRainCloudPacket decode(FriendlyByteBuf buf) {
    boolean start = buf.readBoolean();
    int id = buf.readInt();
    if (!start) return end(id);
    Vec3 center = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    float height = buf.readFloat(), radius = buf.readFloat();
    int ticks = Math.max(1, Math.min(MAX_TICKS, buf.readVarInt()));
    return new S2CRainCloudPacket(true, id, center, height, radius, ticks, buf.readInt(), buf.readVarInt());
  }

  public static void handle(S2CRainCloudPacket p, Supplier<NetworkEvent.Context> ctx) {
    ctx.get().enqueueWork(() -> onClient(p));
    ctx.get().setPacketHandled(true);
  }

  @OnlyIn(Dist.CLIENT)
  private static void onClient(S2CRainCloudPacket p) {
    if (p.start) com.arcane.client.render.RainCloudRenderer.start(p);
    else com.arcane.client.render.RainCloudRenderer.end(p.id);
  }
}
