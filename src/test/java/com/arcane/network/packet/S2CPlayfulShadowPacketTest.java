package com.arcane.network.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class S2CPlayfulShadowPacketTest {
  @Test
  void roundTripsAndClampsTicks() {
    var buf = new FriendlyByteBuf(Unpooled.buffer());
    S2CPlayfulShadowPacket.encode(new S2CPlayfulShadowPacket(42, 600, 0x3A2A4A), buf);
    var back = S2CPlayfulShadowPacket.decode(buf);
    assertEquals(42, back.entityId());
    assertEquals(600, back.ticks());
    assertEquals(0x3A2A4A, back.rgb());
    assertEquals(0, buf.readableBytes());
    assertEquals(S2CPlayfulShadowPacket.MAX_TICKS, new S2CPlayfulShadowPacket(1, 1_000_000, 0).ticks());
    assertEquals(1, new S2CPlayfulShadowPacket(1, -5, 0).ticks());
    var hostile = new FriendlyByteBuf(Unpooled.buffer());
    hostile.writeVarInt(7).writeVarInt(Integer.MAX_VALUE).writeInt(1);
    assertEquals(S2CPlayfulShadowPacket.MAX_TICKS, S2CPlayfulShadowPacket.decode(hostile).ticks(), "o decodificador prende a duracao");
  }
}
