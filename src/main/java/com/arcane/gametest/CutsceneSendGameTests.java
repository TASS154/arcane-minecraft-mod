package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.config.ArcaneConfig;
import com.arcane.execution.CastingService;
import com.arcane.execution.Cutscenes;
import com.arcane.execution.ExecutionResult;
import com.arcane.glyph.GlyphRegistry;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.network.ModNetwork;
import com.arcane.network.packet.S2CCutscenePacket;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * Cutscene dos glifos originais (revamp visual, F7), lado do servidor: so o conjurador recebe, so os 7 glifos da familia
 * {@code original} (lida do registro), so com a regra {@code cutscenes} ligada. Os contadores de {@link ModNetwork} e a regra
 * sao globais, por isso cada teste tem lote proprio e a regra volta ao que era no fim.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class CutsceneSendGameTests extends GameTestSupport {
  /** Os 7 glifos que o registro precisa devolver (guarda do teste; o codigo de producao le a familia, nao esta lista). */
  private static final Set<String> EXPECTED_ORIGINALS = Set.of(
      "time_stop", "rewind", "space_collapse", "annihilate", "eclipse", "genesis", "gravity_inversion");

  private record Fake(ServerPlayer player, EmbeddedChannel channel) {}

  /** Jogador falso com canal embutido (o servidor manda pacote de verdade) que ja domina os glifos pedidos. */
  private static Fake fakePlayer(GameTestHelper h, double x, double z, String... glyphs) {
    var server = h.getLevel().getServer();
    var p = new ServerPlayer(server, h.getLevel(), new com.mojang.authlib.GameProfile(UUID.randomUUID(), "cs-" + UUID.randomUUID().toString().substring(0, 5)));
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

  private static ExecutionResult castAs(GameTestHelper h, ServerPlayer p, GlyphInstance... glyphs) {
    com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(p).set(500f);
    p.setYRot(0);
    p.setXRot(0);
    return CastingService.tryCast(p, new Inscription(List.of(glyphs)), h.getLevel());
  }

  private static Set<ResourceLocation> tierFiveOriginals() {
    Set<ResourceLocation> out = new TreeSet<>();
    GlyphRegistry.all().forEach((id, def) -> { if (def.tier() == 5 && def.families().contains("original")) out.add(id); });
    return out;
  }

  /** A lista elegivel sai do registro: e igual aos glifos de tier 5 da familia original, e sao exatamente os 7 combinados. */
  @GameTest(template = "empty", batch = "cutscene_eligible")
  public static void eligibleListComesFromTheOriginalFamilyInTheRegistry(GameTestHelper h) {
    Set<ResourceLocation> eligible = Cutscenes.eligible();
    h.assertTrue(eligible.equals(tierFiveOriginals()), "a lista elegivel " + eligible + " difere dos glifos de tier 5 da familia original " + tierFiveOriginals());
    Set<String> names = new TreeSet<>();
    for (ResourceLocation id : eligible) {
      h.assertTrue("arcane".equals(id.getNamespace()), "so glifos do mod: " + id);
      names.add(id.getPath());
      h.assertTrue(Cutscenes.isEligible(id), "isEligible concorda com a lista: " + id);
    }
    h.assertTrue(names.equals(new TreeSet<>(EXPECTED_ORIGINALS)), "os 7 originais combinados, e so eles: " + names);
    for (String out : List.of("cut", "domain", "echo", "damage", "self", "hydra", "black_flash")) {
      h.assertTrue(!Cutscenes.isEligible(new ResourceLocation("arcane", out)), out + " nao tem cutscene");
    }
    h.assertTrue(!Cutscenes.isEligible(null), "id nulo nao e elegivel");
    h.succeed();
  }

  /** Original com a regra ligada: 1 pacote so, ao conjurador (nunca a quem esta perto), com o id do glifo e ate 2,5 s. */
  @GameTest(template = "empty", batch = "cutscene_caster", timeoutTicks = 80)
  public static void originalCastSendsOnePacketOnlyToTheCaster(GameTestHelper h) {
    floor(h);
    boolean before = ArcaneConfig.CUTSCENES.get();
    ArcaneConfig.CUTSCENES.set(true);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "gravity_inversion");
      var bystander = fakePlayer(h, 14, 3, "self", "gravity_inversion");
      int sends = ModNetwork.cutsceneSends();
      caster.channel().outboundMessages().clear();
      bystander.channel().outboundMessages().clear();

      var r = castAs(h, caster.player(), g("self"), g("gravity_inversion", "radius", 4.0));
      h.assertTrue(r.success(), "a Inversao da Gravidade deveria conjurar: " + r.message());
      h.assertTrue(ModNetwork.cutsceneSends() == sends + 1, "um pacote por conjuracao (" + (ModNetwork.cutsceneSends() - sends) + ")");
      h.assertTrue(caster.player().getUUID().equals(ModNetwork.lastCutsceneTarget()), "o pacote vai ao conjurador");
      h.assertTrue(!bystander.player().getUUID().equals(ModNetwork.lastCutsceneTarget()), "quem esta perto nao recebe a cutscene");
      S2CCutscenePacket packet = ModNetwork.lastCutscene();
      h.assertTrue(packet != null && packet.glyph().equals(new ResourceLocation("arcane", "gravity_inversion")), "o pacote traz o id do glifo: " + packet);
      h.assertTrue(packet.ticks() >= 1 && packet.ticks() <= 50, "duracao de ate 2,5 s (" + packet.ticks() + " ticks)");
      h.assertTrue(caster.channel().outboundMessages().size() > bystander.channel().outboundMessages().size(),
          "o conjurador recebe mais pacotes que quem esta perto (" + caster.channel().outboundMessages().size() + " x " + bystander.channel().outboundMessages().size() + ")");
      // a mecanica seguiu: o efeito do glifo vale como sempre (a cutscene nao mexe nela)
      h.assertTrue(!caster.player().hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION), "o conjurador nao levita (so quem esta em volta)");
    } finally {
      ArcaneConfig.CUTSCENES.set(before);
    }
    h.succeed();
  }

  /** Cada um dos 7 originais, conjurado de verdade, manda exatamente 1 pacote ao conjurador com o proprio id. */
  @GameTest(template = "empty", batch = "cutscene_all_originals", timeoutTicks = 100)
  public static void everyOriginalGlyphSendsItsOwnCutsceneToTheCaster(GameTestHelper h) {
    floor(h);
    boolean before = ArcaneConfig.CUTSCENES.get();
    boolean altering = ArcaneConfig.WORLD_ALTERING_SPELLS.get();
    ArcaneConfig.CUTSCENES.set(true);
    // O Eclipse troca a hora e o clima do mundo de teste: com "alterar o mundo" desligado ele so faz o visual e os raios.
    ArcaneConfig.WORLD_ALTERING_SPELLS.set(false);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "time_stop", "rewind", "space_collapse", "annihilate", "eclipse", "genesis", "gravity_inversion");
      com.arcane.execution.handlers.OriginalGlyphs.record(caster.player());
      GlyphInstance[][] spells = {
          {g("self"), g("time_stop", "radius", 4.0, "duration", 20.0)},
          {g("self"), g("rewind", "seconds", 1.0)},
          {g("self"), g("space_collapse", "radius", 4.0, "damage", 1.0)},
          {g("self"), g("annihilate", "radius", 2.0, "damage", 1.0)},
          {g("self"), g("eclipse", "radius", 8.0)},
          {g("self"), g("genesis", "radius", 4.0)},
          {g("self"), g("gravity_inversion", "radius", 4.0, "duration", 20.0)},
      };
      String[] names = {"time_stop", "rewind", "space_collapse", "annihilate", "eclipse", "genesis", "gravity_inversion"};
      h.assertTrue(spells.length == EXPECTED_ORIGINALS.size(), "os 7 originais estao no roteiro");
      for (int i = 0; i < spells.length; i++) {
        int sends = ModNetwork.cutsceneSends();
        var r = castAs(h, caster.player(), spells[i]);
        h.assertTrue(r.success(), names[i] + " deveria conjurar: " + r.message());
        h.assertTrue(ModNetwork.cutsceneSends() == sends + 1, names[i] + ": exatamente 1 cutscene (" + (ModNetwork.cutsceneSends() - sends) + ")");
        h.assertTrue(caster.player().getUUID().equals(ModNetwork.lastCutsceneTarget()), names[i] + ": vai ao conjurador");
        h.assertTrue(ModNetwork.lastCutscene().glyph().equals(new ResourceLocation("arcane", names[i])), names[i] + ": id do glifo no pacote (" + ModNetwork.lastCutscene().glyph() + ")");
      }
    } finally {
      ArcaneConfig.WORLD_ALTERING_SPELLS.set(altering);
      ArcaneConfig.CUTSCENES.set(before);
    }
    h.succeed();
  }

  /** Regra desligada: nenhum pacote, mas a magia acontece igual (a criatura em volta e congelada). */
  @GameTest(template = "empty", batch = "cutscene_rule_off", timeoutTicks = 80)
  public static void ruleOffSendsNothingAndTheSpellStillWorks(GameTestHelper h) {
    floor(h);
    boolean before = ArcaneConfig.CUTSCENES.get();
    ArcaneConfig.CUTSCENES.set(false);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "time_stop", "genesis");
      var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 1, 4));
      int sends = ModNetwork.cutsceneSends();
      h.assertTrue(!Cutscenes.ruleOn(), "a regra esta desligada");
      var r = castAs(h, caster.player(), g("self"), g("time_stop", "radius", 6.0, "duration", 20.0));
      h.assertTrue(r.success(), "Parar o Tempo deveria conjurar: " + r.message());
      h.assertTrue(com.arcane.execution.handlers.OriginalGlyphs.isFrozen(pig), "a mecanica nao muda: o porco foi congelado");
      var r2 = castAs(h, caster.player(), g("self"), g("genesis", "radius", 4.0));
      h.assertTrue(r2.success(), "Genese deveria conjurar: " + r2.message());
      h.assertTrue(ModNetwork.cutsceneSends() == sends, "regra desligada: nenhuma cutscene (" + (ModNetwork.cutsceneSends() - sends) + ")");
      h.assertTrue(!Cutscenes.maybeSend(caster.player(), new ResourceLocation("arcane", "time_stop")), "maybeSend recusa com a regra desligada");
      // ligar de novo volta a mandar
      ArcaneConfig.CUTSCENES.set(true);
      h.assertTrue(Cutscenes.maybeSend(caster.player(), new ResourceLocation("arcane", "time_stop")), "ligada, manda");
      h.assertTrue(ModNetwork.cutsceneSends() == sends + 1, "um pacote depois de ligar");
    } finally {
      ArcaneConfig.CUTSCENES.set(before);
    }
    h.succeed();
  }

  /** Corte (tier 1) e criaturas que conjuram: nenhuma cutscene. Espectador e quem nao e jogador tambem nao recebem. */
  @GameTest(template = "empty", batch = "cutscene_not_eligible", timeoutTicks = 80)
  public static void cutAndNonPlayersAndSpectatorsGetNoCutscene(GameTestHelper h) {
    floor(h);
    boolean before = ArcaneConfig.CUTSCENES.get();
    ArcaneConfig.CUTSCENES.set(true);
    try {
      var caster = fakePlayer(h, 3, 3, "self", "ray", "cut", "time_stop");
      var pigTarget = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 1, 5));
      int sends = ModNetwork.cutsceneSends();

      var r = castAs(h, caster.player(), g("ray"), g("cut", "amount", 3.0));
      h.assertTrue(r.success(), "Corte deveria conjurar: " + r.message());
      h.assertTrue(ModNetwork.cutsceneSends() == sends, "Corte nao tem cutscene (" + (ModNetwork.cutsceneSends() - sends) + ")");
      h.assertTrue(!Cutscenes.maybeSend(caster.player(), new ResourceLocation("arcane", "cut")), "maybeSend recusa o Corte");

      // um mob que conjura um original: o efeito acontece, ninguem recebe cutscene
      var pigCaster = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
      var rm = CastingService.tryCast(pigCaster, new Inscription(List.of(g("self"), g("time_stop", "radius", 4.0, "duration", 20.0))), h.getLevel());
      h.assertTrue(rm.success(), "o porco conjura Parar o Tempo: " + rm.message());
      h.assertTrue(ModNetwork.cutsceneSends() == sends, "quem nao e jogador nao manda cutscene");
      h.assertTrue(!Cutscenes.maybeSend(pigCaster, new ResourceLocation("arcane", "time_stop")), "maybeSend recusa quem nao e jogador");
      h.assertTrue(!Cutscenes.maybeSend(null, new ResourceLocation("arcane", "time_stop")), "maybeSend recusa conjurador nulo");

      // espectador: nao recebe
      caster.player().setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
      h.assertTrue(!Cutscenes.maybeSend(caster.player(), new ResourceLocation("arcane", "time_stop")), "espectador nao recebe cutscene");
      h.assertTrue(ModNetwork.cutsceneSends() == sends, "nenhum pacote para o espectador");
      caster.player().setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
      pigTarget.discard();
    } finally {
      ArcaneConfig.CUTSCENES.set(before);
    }
    h.succeed();
  }

  /** Dominio (modificador de tier 3): nenhuma cutscene, nem na conjuracao nem quando a casca se desfaz. */
  @GameTest(template = "ritual_arena", batch = "cutscene_domain", timeoutTicks = 220)
  public static void domainGetsNoCutscene(GameTestHelper h) {
    for (int x = 0; x < 15; x++) for (int z = 0; z < 15; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
    boolean before = ArcaneConfig.CUTSCENES.get();
    ArcaneConfig.CUTSCENES.set(true);
    var caster = fakePlayer(h, 7, 7, "barrier", "shape_dome", "domain", "damage");
    com.arcane.execution.Zones.clearFor(caster.player().getUUID());
    int sends = ModNetwork.cutsceneSends();
    var r = castAs(h, caster.player(), g("barrier"), g("shape_dome"), g("domain", "seconds", 5.0, "interval", 1.0), g("damage", "amount", 0.5));
    h.assertTrue(r.success(), "o Dominio deveria conjurar: " + r.message());
    h.assertTrue(com.arcane.execution.Zones.activeFor(caster.player().getUUID()) == 1, "o Dominio conta como zona (a magia aconteceu)");
    h.assertTrue(ModNetwork.cutsceneSends() == sends, "Dominio nao manda cutscene (" + (ModNetwork.cutsceneSends() - sends) + ")");
    h.assertTrue(!Cutscenes.maybeSend(caster.player(), new ResourceLocation("arcane", "domain")), "maybeSend recusa o Dominio");
    // espera a zona acabar sozinha (5 s) para nao deixar casca de barreira para os outros testes
    h.runAfterDelay(140, () -> {
      ArcaneConfig.CUTSCENES.set(before);
      h.assertTrue(com.arcane.execution.Zones.activeFor(caster.player().getUUID()) == 0, "o Dominio acabou");
      h.assertTrue(ModNetwork.cutsceneSends() == sends, "nem no fim do Dominio ha cutscene");
      h.succeed();
    });
  }

  /** O pacote vai e volta pela rede e o decodificador prende a duracao (hostil ou absurda) entre 1 tick e 2,5 s. */
  @GameTest(template = "empty", batch = "cutscene_wire")
  public static void cutscenePacketRoundTripsAndClampsTheDuration(GameTestHelper h) {
    var id = new ResourceLocation("arcane", "annihilate");
    var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
    S2CCutscenePacket.encode(new S2CCutscenePacket(id, 40), buf);
    var back = S2CCutscenePacket.decode(buf);
    h.assertTrue(back.glyph().equals(id) && back.ticks() == 40, "ida e volta: " + back);
    h.assertTrue(buf.readableBytes() == 0, "nao sobra nada no buffer");
    h.assertTrue(new S2CCutscenePacket(id, 100000).ticks() == S2CCutscenePacket.MAX_TICKS, "teto de 2,5 s");
    h.assertTrue(S2CCutscenePacket.MAX_TICKS == 50, "2,5 s sao 50 ticks");
    h.assertTrue(new S2CCutscenePacket(id, -5).ticks() == 1 && new S2CCutscenePacket(id, 0).ticks() == 1, "no minimo 1 tick");
    var hostile = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
    hostile.writeResourceLocation(id);
    hostile.writeVarInt(Integer.MAX_VALUE);
    h.assertTrue(S2CCutscenePacket.decode(hostile).ticks() == S2CCutscenePacket.MAX_TICKS, "duracao hostil presa no teto");
    h.assertTrue(Cutscenes.TICKS <= S2CCutscenePacket.MAX_TICKS, "o servidor nunca pede mais que o teto");
    h.succeed();
  }
}
