package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.CastingService;
import com.arcane.execution.ExecutionResult;
import com.arcane.execution.SpellElement;
import com.arcane.execution.handlers.LifeEffects;
import com.arcane.inscription.Inscription;
import com.arcane.network.ModNetwork;
import com.arcane.network.packet.S2CPlayfulShadowPacket;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Sombra Brincalhona (revamp visual): o servidor manda UM pacote ({@link S2CPlayfulShadowPacket}) por ativacao e nenhuma
 * particula de tinta; o bichinho e desenhado no cliente. Os contadores de {@link ModNetwork} sao globais, por isso cada teste
 * tem lote proprio (lotes rodam em paralelo dentro de si).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class PlayfulShadowGameTests extends GameTestSupport {
  private record Fake(ServerPlayer player, EmbeddedChannel channel) {}

  private static Fake fakePlayer(GameTestHelper h, double x, double z) {
    var server = h.getLevel().getServer();
    var p = new ServerPlayer(server, h.getLevel(), new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ps-" + UUID.randomUUID().toString().substring(0, 5)));
    var link = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    var channel = new EmbeddedChannel(link);
    new net.minecraft.server.network.ServerGamePacketListenerImpl(server, link, p);
    var pos = h.absoluteVec(new net.minecraft.world.phys.Vec3(x, 1, z));
    p.moveTo(pos.x, pos.y, pos.z);
    p.setYRot(0);
    p.setXRot(0);
    var grimoire = com.arcane.grimoire.GrimoireAttachments.get(p).orElseThrow(() -> new RuntimeException("sem grimorio"));
    for (String id : List.of("self", "playful_shadow")) grimoire.learnGlyph(new ResourceLocation("arcane", id), com.arcane.grimoire.GlyphKnowledge.MASTERED);
    com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(p).set(500f);
    TestPlayers.add(h, p);
    return new Fake(p, channel);
  }

  private static ExecutionResult shadow(GameTestHelper h, net.minecraft.world.entity.LivingEntity who, double duration) {
    if (who instanceof ServerPlayer p) com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(p).set(500f);
    return CastingService.tryCast(who, new Inscription(List.of(g("self"), g("playful_shadow", "duration", duration))), h.getLevel());
  }

  /** Um cast manda 1 pacote com o id do alvo, a duracao do glifo e a cor do elemento (Sombra). */
  @GameTest(template = "empty", batch = "playful_shadow_start", timeoutTicks = 60)
  public static void playfulShadowSendsOneStartPacketForTheTarget(GameTestHelper h) {
    floor(h);
    LifeEffects.PlayfulShadow.clearActive();
    var caster = fakePlayer(h, 3, 3);
    int sends = ModNetwork.playfulShadowSends();
    var r = shadow(h, caster.player(), 600.0);
    h.assertTrue(r.success(), "a Sombra Brincalhona deveria conjurar: " + r.message());
    h.assertTrue(ModNetwork.playfulShadowSends() == sends + 1, "um pacote por conjuracao (" + (ModNetwork.playfulShadowSends() - sends) + ")");
    h.assertTrue(caster.player().getUUID().equals(ModNetwork.lastPlayfulShadowTarget()), "o pacote e do conjurador (ele e o alvo)");
    S2CPlayfulShadowPacket packet = ModNetwork.lastPlayfulShadow();
    h.assertTrue(packet != null, "o pacote ficou registrado");
    h.assertTrue(packet.entityId() == caster.player().getId(), "o pacote leva o id do alvo (" + packet.entityId() + ")");
    h.assertTrue(packet.ticks() == 600, "duracao do glifo (" + packet.ticks() + ")");
    h.assertTrue(packet.rgb() == SpellElement.SHADOW.color(), "cor do elemento da magia (Sombra)");
    LifeEffects.PlayfulShadow.clearActive();
    h.succeed();
  }

  /** Enquanto a sombra esta ativa o servidor nao reenvia; so uma duracao que passa o fim atual em 20 ticks renova. Mob alvo tambem recebe. */
  @GameTest(template = "empty", batch = "playful_shadow_renew", timeoutTicks = 80)
  public static void playfulShadowDoesNotResendWhileActiveAndRenewsOnlyWhenLonger(GameTestHelper h) {
    floor(h);
    LifeEffects.PlayfulShadow.clearActive();
    var caster = fakePlayer(h, 3, 3);
    int sends = ModNetwork.playfulShadowSends();
    h.assertTrue(shadow(h, caster.player(), 600.0).success(), "1o cast");
    h.assertTrue(ModNetwork.playfulShadowSends() == sends + 1, "1o cast manda");
    h.assertTrue(shadow(h, caster.player(), 600.0).success(), "2o cast");
    h.assertTrue(ModNetwork.playfulShadowSends() == sends + 1, "o 2o cast com a sombra ativa nao reenvia (" + (ModNetwork.playfulShadowSends() - sends) + ")");
    h.assertTrue(shadow(h, caster.player(), 610.0).success(), "3o cast");
    h.assertTrue(ModNetwork.playfulShadowSends() == sends + 1, "fim so 10 ticks maior: nao renova");
    h.assertTrue(shadow(h, caster.player(), 700.0).success(), "4o cast");
    h.assertTrue(ModNetwork.playfulShadowSends() == sends + 2, "fim 100 ticks maior: renova (" + (ModNetwork.playfulShadowSends() - sends) + ")");
    h.assertTrue(ModNetwork.lastPlayfulShadow().ticks() == 700, "a renovacao leva a nova duracao");

    // o alvo nao precisa ser jogador: um porco que conjura recebe a propria sombra, com o proprio id
    var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(5, 1, 5));
    int before = ModNetwork.playfulShadowSends();
    var r = shadow(h, pig, 600.0);
    h.assertTrue(r.success(), "o porco conjura: " + r.message());
    h.assertTrue(ModNetwork.playfulShadowSends() == before + 1, "um pacote para o mob (" + (ModNetwork.playfulShadowSends() - before) + ")");
    h.assertTrue(ModNetwork.lastPlayfulShadow().entityId() == pig.getId(), "o pacote leva o id do mob");
    LifeEffects.PlayfulShadow.clearActive();
    h.succeed();
  }

  /** Nenhuma particula do jogo base (nem a tinta de lula de antes) sai da Sombra Brincalhona, nem durante a duracao. */
  @GameTest(template = "empty", batch = "playful_shadow_no_particles", timeoutTicks = 100)
  public static void playfulShadowSendsNoVanillaParticles(GameTestHelper h) {
    floor(h);
    LifeEffects.PlayfulShadow.clearActive();
    var caster = fakePlayer(h, 3, 3);
    caster.channel().outboundMessages().clear();
    var r = shadow(h, caster.player(), 100.0);
    h.assertTrue(r.success(), "conjurou: " + r.message());
    h.runAfterDelay(40, () -> {
      List<String> particles = caster.channel().outboundMessages().stream()
          .filter(m -> m instanceof ClientboundLevelParticlesPacket)
          .map(m -> String.valueOf(net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES.getKey(((ClientboundLevelParticlesPacket) m).getParticle().getType())))
          .toList();
      h.assertTrue(particles.stream().noneMatch(id -> id.equals("minecraft:squid_ink")), "sem tinta de lula: " + particles);
      h.assertTrue(particles.stream().noneMatch(id -> id.startsWith("minecraft:")), "nenhuma particula do jogo base: " + particles);
      LifeEffects.PlayfulShadow.clearActive();
      h.succeed();
    });
  }
}
