package com.arcane.network.packet;

import com.arcane.client.render.EdgeSweep;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Pulso de bordas do glifo Eco, so para quem conjurou. O servidor decide o que e revelado (a mecanica nao mudou) e manda:
 * a origem do pulso, o raio final do anel, a cor primaria e a secundaria do elemento, o bloco base e os pontos revelados em
 * formato compacto ({@link EdgeSweep#BYTES_PER_POINT} bytes por ponto: dx, dy, dz relativos ao bloco base e a mascara das
 * faces que tocam parede). O cliente desenha o anel e as arestas ({@code EdgePulseRenderer}).
 */
public record S2CEdgePulsePacket(Vec3 origin, float radius, int rgb, int rgb2, BlockPos base, int count, byte[] points) {
  /** Pontos revelados por Eco (o limite da mecanica) e tamanho maximo dos dados. */
  public static final int MAX_POINTS = 700;
  public static final int BYTES_PER_POINT = EdgeSweep.BYTES_PER_POINT;
  /** Raio aceito no cliente (o do glifo vai de 4 a 32). */
  public static final float MAX_RADIUS = 64f;

  public S2CEdgePulsePacket {
    count = Math.max(0, Math.min(count, Math.min(MAX_POINTS, points.length / BYTES_PER_POINT)));
  }

  public int dx(int i) { return points[i * BYTES_PER_POINT]; }

  public int dy(int i) { return points[i * BYTES_PER_POINT + 1]; }

  public int dz(int i) { return points[i * BYTES_PER_POINT + 2]; }

  /** Bit f = a celula vizinha na direcao {@code Direction.get3DDataValue() == f} e solida. */
  public int faces(int i) { return points[i * BYTES_PER_POINT + 3] & 63; }

  /** Ponto {@code i} em coordenadas do mundo. */
  public BlockPos cell(int i) { return base.offset(dx(i), dy(i), dz(i)); }

  public static void encode(S2CEdgePulsePacket p, FriendlyByteBuf buf) {
    buf.writeDouble(p.origin.x).writeDouble(p.origin.y).writeDouble(p.origin.z);
    buf.writeFloat(p.radius);
    buf.writeInt(p.rgb).writeInt(p.rgb2);
    buf.writeBlockPos(p.base);
    buf.writeVarInt(p.count);
    buf.writeBytes(p.points, 0, p.count * BYTES_PER_POINT);
  }

  public static S2CEdgePulsePacket decode(FriendlyByteBuf buf) {
    Vec3 origin = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    float radius = Math.max(0f, Math.min(MAX_RADIUS, buf.readFloat()));
    int rgb = buf.readInt(), rgb2 = buf.readInt();
    BlockPos base = buf.readBlockPos();
    int count = Math.max(0, Math.min(MAX_POINTS, buf.readVarInt()));
    byte[] points = new byte[count * BYTES_PER_POINT];
    buf.readBytes(points);
    return new S2CEdgePulsePacket(origin, radius, rgb, rgb2, base, count, points);
  }

  public static void handle(S2CEdgePulsePacket p, Supplier<NetworkEvent.Context> ctx) {
    ctx.get().enqueueWork(() -> onClient(p));
    ctx.get().setPacketHandled(true);
  }

  @OnlyIn(Dist.CLIENT)
  private static void onClient(S2CEdgePulsePacket p) {
    com.arcane.client.render.EdgePulseRenderer.start(p);
  }
}
