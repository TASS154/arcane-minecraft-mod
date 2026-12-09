package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.CastingService;
import com.arcane.execution.ExecutionResult;
import com.arcane.execution.SpellElement;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.network.ModNetwork;
import com.arcane.network.packet.S2CEdgePulsePacket;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Pulso de bordas do Eco (revamp visual, F5): o servidor continua escolhendo os mesmos pontos (celulas de ar fora do ceu
 * aberto que tocam parede, no maximo 700, raio de 4 a 32), mas agora manda UM pacote so ao conjurador em vez de uma
 * particula vanilla por ponto. Os contadores de {@link ModNetwork} sao globais, por isso cada teste tem lote proprio.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class EdgePulseGameTests extends GameTestSupport {
  /** Sala fechada: chao em y=0 e teto em y=4 sobre este quadrado (com folga em volta do cubo de sorteio do Eco). */
  private static final int ROOM_FROM = -7, ROOM_TO = 13;

  private record Fake(ServerPlayer player, EmbeddedChannel channel) {}

  /** Jogador falso que guarda o canal embutido, para o teste ler tudo o que o servidor mandou a ele. */
  private static Fake fakePlayer(GameTestHelper h, double x, double z, String... glyphs) {
    var server = h.getLevel().getServer();
    var p = new ServerPlayer(server, h.getLevel(), new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ep-" + UUID.randomUUID().toString().substring(0, 5)));
    var link = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    var channel = new EmbeddedChannel(link);
    new net.minecraft.server.network.ServerGamePacketListenerImpl(server, link, p);
    var pos = h.absoluteVec(new net.minecraft.world.phys.Vec3(x, 1, z));
    p.moveTo(pos.x, pos.y, pos.z);
    p.setYRot(0);
    p.setXRot(0);
    var grimoire = com.arcane.grimoire.GrimoireAttachments.get(p).orElseThrow(() -> new RuntimeException("sem grimorio"));
    for (String id : glyphs) grimoire.learnGlyph(new ResourceLocation("arcane", id), com.arcane.grimoire.GlyphKnowledge.MASTERED);
    com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(p).set(500f);
    TestPlayers.add(h, p);
    return new Fake(p, channel);
  }

  private static void sealedRoom(GameTestHelper h, boolean on) {
    for (int x = ROOM_FROM; x <= ROOM_TO; x++) {
      for (int z = ROOM_FROM; z <= ROOM_TO; z++) {
        h.setBlock(new BlockPos(x, 0, z), on ? Blocks.STONE : Blocks.AIR);
        h.setBlock(new BlockPos(x, 4, z), on ? Blocks.STONE : Blocks.AIR);
      }
    }
  }

  private static ExecutionResult echo(GameTestHelper h, ServerPlayer p, double radius) {
    com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(p).set(500f);
    return CastingService.tryCast(p, new Inscription(List.of(g("self"), g("echo", "radius", radius))), h.getLevel());
  }

  /** Particulas do jogo base (namespace minecraft) mandadas ao canal; as do mod (namespace arcane) nao contam. */
  private static List<String> vanillaParticles(EmbeddedChannel channel) {
    return channel.outboundMessages().stream()
        .filter(m -> m instanceof ClientboundLevelParticlesPacket)
        .map(m -> String.valueOf(net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES.getKey(((ClientboundLevelParticlesPacket) m).getParticle().getType())))
        .filter(id -> id.startsWith("minecraft:"))
        .toList();
  }

  /** Cada ponto mandado e mesmo uma celula de ar fora do ceu aberto, e cada bit da mascara bate com um vizinho solido. */
  private static void assertPointsAreRevealedWalls(GameTestHelper h, S2CEdgePulsePacket pulse, BlockPos origin, int radius) {
    var level = h.getLevel();
    for (int i = 0; i < pulse.count(); i++) {
      BlockPos q = pulse.cell(i);
      h.assertTrue(Math.abs(q.getX() - origin.getX()) <= radius && Math.abs(q.getY() - origin.getY()) <= radius
          && Math.abs(q.getZ() - origin.getZ()) <= radius, "o ponto " + i + " cai fora do cubo do raio " + radius + ": " + q);
      h.assertTrue(level.getBlockState(q).isAir(), "o ponto " + i + " deveria ser ar: " + q);
      h.assertTrue(!level.canSeeSky(q), "o ponto " + i + " nao deveria ver o ceu: " + q);
      h.assertTrue(pulse.faces(i) != 0, "o ponto " + i + " sem nenhuma face de parede");
      for (Direction d : Direction.values()) {
        BlockPos n = q.relative(d);
        boolean solid = level.getBlockState(n).isSolidRender(level, n);
        boolean flagged = (pulse.faces(i) & (1 << d.get3DDataValue())) != 0;
        h.assertTrue(solid == flagged, "a mascara do ponto " + i + " erra a direcao " + d + " (solido " + solid + ", marcado " + flagged + ")");
      }
    }
  }

  /**
   * O Eco manda o pulso so ao conjurador, no maximo 700 pontos, e nenhuma particula do jogo base (nem ao conjurador, nem a
   * quem esta perto). Numa sala fechada o sorteio enche os 700 pontos.
   */
  @GameTest(template = "empty", batch = "edge_pulse_caster", timeoutTicks = 80)
  public static void echoSendsThePulseOnlyToTheCasterUpTo700PointsWithoutVanillaParticles(GameTestHelper h) {
    floor(h);
    sealedRoom(h, true);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "echo");
      var bystander = fakePlayer(h, 4, 4, "self", "echo");
      int sends = ModNetwork.edgePulseSends();
      caster.channel().outboundMessages().clear();
      bystander.channel().outboundMessages().clear();
      BlockPos origin = caster.player().blockPosition();

      var r = echo(h, caster.player(), 6.0);
      h.assertTrue(r.success(), "o Eco deveria conjurar: " + r.message());
      h.assertTrue(ModNetwork.edgePulseSends() == sends + 1, "um pacote por conjuracao (" + (ModNetwork.edgePulseSends() - sends) + ")");
      h.assertTrue(caster.player().getUUID().equals(ModNetwork.lastEdgePulseTarget()), "o pacote vai ao conjurador");
      h.assertTrue(!bystander.player().getUUID().equals(ModNetwork.lastEdgePulseTarget()), "quem esta perto nao recebe o contorno");

      S2CEdgePulsePacket pulse = ModNetwork.lastEdgePulse();
      h.assertTrue(pulse != null, "o pacote ficou registrado");
      h.assertTrue(pulse.count() == S2CEdgePulsePacket.MAX_POINTS, "a sala fechada enche o limite de 700 pontos (" + pulse.count() + ")");
      h.assertTrue(pulse.count() <= 700, "nunca mais que 700 pontos");
      h.assertTrue(pulse.radius() == 6f, "o raio final do anel e o do glifo (" + pulse.radius() + ")");
      h.assertTrue(pulse.rgb() == SpellElement.SOUND.color(), "cor do elemento do Eco");
      h.assertTrue(pulse.origin().distanceTo(caster.player().position()) < caster.player().getBbHeight(), "o pulso nasce no conjurador");
      h.assertTrue(pulse.base().equals(origin), "pontos relativos ao bloco do conjurador");
      assertPointsAreRevealedWalls(h, pulse, origin, 6);

      h.assertTrue(!caster.channel().outboundMessages().isEmpty(), "o canal do conjurador registra o que o servidor manda (controle do teste)");
      h.assertTrue(vanillaParticles(caster.channel()).isEmpty(), "nenhuma particula do jogo base para o conjurador: " + vanillaParticles(caster.channel()));
      h.assertTrue(vanillaParticles(bystander.channel()).isEmpty(), "nenhuma particula do jogo base para quem esta perto: " + vanillaParticles(bystander.channel()));
      h.assertTrue(bystander.channel().outboundMessages().size() < caster.channel().outboundMessages().size(),
          "quem esta perto recebe menos pacotes que o conjurador (" + bystander.channel().outboundMessages().size() + " x "
              + caster.channel().outboundMessages().size() + ")");
    } finally {
      sealedRoom(h, false);
    }
    h.succeed();
  }

  /** Raio fora do intervalo do glifo e preso em 4 a 32; um conjurador que nao e jogador nao manda nada; os pontos batem com o mundo. */
  @GameTest(template = "empty", batch = "edge_pulse_data", timeoutTicks = 80)
  public static void echoPulseKeepsTheRadiusRangeTheWallRuleAndIgnoresMobs(GameTestHelper h) {
    floor(h);
    sealedRoom(h, true);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "echo");
      BlockPos origin = caster.player().blockPosition();

      int sends = ModNetwork.edgePulseSends();
      h.assertTrue(echo(h, caster.player(), 100.0).success(), "Eco com raio enorme conjura");
      h.assertTrue(ModNetwork.lastEdgePulse().radius() == 32f, "raio preso em 32 (" + ModNetwork.lastEdgePulse().radius() + ")");
      h.assertTrue(ModNetwork.lastEdgePulse().count() <= 700, "ate 700 pontos (" + ModNetwork.lastEdgePulse().count() + ")");
      assertPointsAreRevealedWalls(h, ModNetwork.lastEdgePulse(), origin, 32);

      h.assertTrue(echo(h, caster.player(), 1.0).success(), "Eco com raio minimo conjura");
      h.assertTrue(ModNetwork.lastEdgePulse().radius() == 4f, "raio preso em 4 (" + ModNetwork.lastEdgePulse().radius() + ")");
      assertPointsAreRevealedWalls(h, ModNetwork.lastEdgePulse(), origin, 4);
      h.assertTrue(ModNetwork.lastEdgePulse().count() > 0, "dentro da sala ha parede a revelar");
      h.assertTrue(ModNetwork.edgePulseSends() == sends + 2, "um pacote por conjuracao");

      // quem nao e jogador nao tem para quem mandar o contorno
      var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 1, 3));
      int before = ModNetwork.edgePulseSends();
      CastingService.tryCast(pig, new Inscription(List.of(g("self"), g("echo", "radius", 6.0))), h.getLevel());
      h.assertTrue(ModNetwork.edgePulseSends() == before, "um mob que conjura o Eco nao manda pulso");
    } finally {
      sealedRoom(h, false);
    }
    h.succeed();
  }

  /** O pacote vai e volta pela rede sem perder nada e o decodificador prende valores absurdos. */
  @GameTest(template = "empty", batch = "edge_pulse_wire")
  public static void edgePulsePacketRoundTripsAndClampsHostileInput(GameTestHelper h) {
    byte[] points = new byte[S2CEdgePulsePacket.MAX_POINTS * S2CEdgePulsePacket.BYTES_PER_POINT];
    for (int i = 0; i < 5; i++) {
      points[i * 4] = (byte) (i - 2);
      points[i * 4 + 1] = (byte) (3 - i);
      points[i * 4 + 2] = (byte) (i * 2);
      points[i * 4 + 3] = (byte) (1 << i);
    }
    var original = new S2CEdgePulsePacket(new net.minecraft.world.phys.Vec3(1.5, 64.9, -3.25), 12f, 0x112233, 0x445566, new BlockPos(10, 64, -4), 5, points);
    var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
    S2CEdgePulsePacket.encode(original, buf);
    var back = S2CEdgePulsePacket.decode(buf);
    h.assertTrue(back.count() == 5 && back.radius() == 12f && back.rgb() == 0x112233 && back.rgb2() == 0x445566, "campos de cabecalho");
    h.assertTrue(back.origin().equals(original.origin()) && back.base().equals(original.base()), "origem e base");
    for (int i = 0; i < 5; i++) {
      h.assertTrue(back.dx(i) == i - 2 && back.dy(i) == 3 - i && back.dz(i) == i * 2 && back.faces(i) == (1 << i), "ponto " + i);
    }
    h.assertTrue(buf.readableBytes() == 0, "nao sobra nada no buffer");
    // contagem maior que os dados e cortada nos dados; mais de 700 e cortado em 700
    var over = new S2CEdgePulsePacket(net.minecraft.world.phys.Vec3.ZERO, 5f, 0, 0, BlockPos.ZERO, 5000, points);
    h.assertTrue(over.count() == S2CEdgePulsePacket.MAX_POINTS, "no maximo 700 pontos (" + over.count() + ")");
    var short_ = new S2CEdgePulsePacket(net.minecraft.world.phys.Vec3.ZERO, 5f, 0, 0, BlockPos.ZERO, 50, new byte[8]);
    h.assertTrue(short_.count() == 2, "a contagem acompanha os dados (" + short_.count() + ")");
    // raio hostil na rede
    var hostile = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
    S2CEdgePulsePacket.encode(new S2CEdgePulsePacket(net.minecraft.world.phys.Vec3.ZERO, 1e9f, 0, 0, BlockPos.ZERO, 0, new byte[0]), hostile);
    h.assertTrue(S2CEdgePulsePacket.decode(hostile).radius() == S2CEdgePulsePacket.MAX_RADIUS, "o raio e preso no decodificador");
    h.succeed();
  }
}
