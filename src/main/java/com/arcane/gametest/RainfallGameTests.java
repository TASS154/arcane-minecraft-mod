package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.CastingService;
import com.arcane.execution.ExecutionResult;
import com.arcane.execution.ReactionZones;
import com.arcane.execution.Wetness;
import com.arcane.execution.Zones;
import com.arcane.execution.handlers.RainfallFormHandler;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.inscription.InscriptionCompiler;
import com.arcane.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Forma Chuva (rodada 5, item 8; desenho em docs/PROPOSTA_FORMA_CHUVA.md): so atinge quem esta sem teto, pulsa a cada
 * segundo por 6 s, molha (sem Fogo), desce ate o teto dentro de casa, combina com os efeitos seguintes e falha sem chao.
 * O jogador olha para baixo (xRot 90): a mira cai no chao debaixo dele, e o circulo de raio 5 fica em volta.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class RainfallGameTests extends GameTestSupport {

  /** Jogador que conjura olhando para baixo ou para o alto (xRot): cast() de GameTestSupport zera a mira, por isso este. */
  private static ServerPlayer looker(GameTestHelper h, double x, double z, float xRot, String... learned) {
    var p = Phase5GameTests.player(h, x, z, learned);
    p.setYRot(0);
    p.setXRot(xRot);
    return p;
  }

  private static ExecutionResult castAt(GameTestHelper h, ServerPlayer p, float xRot, GlyphInstance... glyphs) {
    p.setYRot(0);
    p.setXRot(xRot);
    return CastingService.tryCast(p, new Inscription(List.of(glyphs)), h.getLevel());
  }

  /** Pig com a vida cheia, na posicao relativa do teste (um bloco acima do chao). */
  private static Pig rainPig(GameTestHelper h, int x, int z) {
    var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(x, 1, z));
    // Sem empurrao: o golpe do Dano empurra o pig para fora do circulo em 2 pulsos e o teste conta pulsos, nao o knockback
    pig.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
    return pig;
  }

  /** Teto de pedra sobre a cabeca do pig (uma celula acima do corpo dele). */
  private static void roofOver(GameTestHelper h, int x, int y, int z) {
    h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
  }

  /** Sem teto recebe a gota; com teto por cima da cabeca, nao. A nuvem fica sobre o chao aonde se mira. */
  @GameTest(template = "empty", batch = "rainfall_roof", timeoutTicks = 80)
  public static void rainHitsTheOpenAndSparesTheRoofed(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "damage");
    var open = rainPig(h, 3, 6);
    var roofed = rainPig(h, 5, 3);
    roofOver(h, 5, 3, 3);
    float openBefore = open.getHealth(), roofedBefore = roofed.getHealth();
    var r = castAt(h, p, 90f, g("rainfall"), g("damage", "amount", 1.0));
    h.assertTrue(r.success(), "a Chuva deveria conjurar sobre o chao: " + r.message());
    h.runAfterDelay(2, () -> {
      h.assertTrue(open.getHealth() < openBefore, "sem teto, a gota deveria ferir (vida " + open.getHealth() + ")");
      h.assertTrue(roofed.getHealth() == roofedBefore, "com teto sobre a cabeca, nada deveria cair (vida " + roofed.getHealth() + ")");
      Zones.clearFor(p.getUUID());
      h.succeed();
    });
  }

  /** Um pulso por segundo durante 6 s: gotas no conjurar (t=0), 20, 40, 60, 80 e 100 ticks; depois a zona acaba. */
  @GameTest(template = "empty", batch = "rainfall_pulse", timeoutTicks = 200)
  public static void rainPulsesOncePerSecondForSixSeconds(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "damage");
    var pig = rainPig(h, 3, 6);
    float before = pig.getHealth();
    var r = castAt(h, p, 90f, g("rainfall"), g("damage", "amount", 1.0));
    h.assertTrue(r.success(), "conjurou: " + r.message());
    h.assertTrue(Zones.activeFor(p.getUUID()) == 1, "a Chuva vira uma zona de 6 s");
    h.runAfterDelay(45, () -> {
      h.assertTrue(pig.getHealth() == before - 3, "3 pulsos ate o tick 45 (vida " + pig.getHealth() + ", antes " + before + ")");
      h.assertTrue(Zones.activeFor(p.getUUID()) == 1, "ainda chovendo aos 2,25 s");
    });
    h.runAfterDelay(140, () -> {
      h.assertTrue(pig.getHealth() == before - 6, "6 pulsos no total, sem pulso extra (vida " + pig.getHealth() + ")");
      h.assertTrue(Zones.activeFor(p.getUUID()) == 0, "a zona acabou depois de 6 s");
      h.succeed();
    });
  }

  /** Sem Fogo, quem esta sem teto fica molhado; quem esta coberto nao. */
  @GameTest(template = "empty", batch = "rainfall_wet", timeoutTicks = 80)
  public static void unroofedCreaturesGetWetWithoutFire(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "damage");
    var open = rainPig(h, 3, 6);
    var roofed = rainPig(h, 5, 3);
    roofOver(h, 5, 3, 3);
    castAt(h, p, 90f, g("rainfall"), g("damage", "amount", 1.0));
    h.runAfterDelay(2, () -> {
      h.assertTrue(Wetness.isSoaked(open), "a criatura sem teto deveria estar molhada");
      h.assertTrue(!Wetness.isSoaked(roofed), "a criatura com teto nao deveria estar molhada");
      Zones.clearFor(p.getUUID());
      h.succeed();
    });
  }

  /** Com Fogo, a gota nao molha (vapor) e a criatura sem teto pega fogo; a coberta nao. */
  @GameTest(template = "empty", batch = "rainfall_fire", timeoutTicks = 80)
  public static void rainWithFireBurnsTheUnroofedAndDoesNotSoak(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "fire");
    var open = rainPig(h, 3, 6);
    var roofed = rainPig(h, 5, 3);
    roofOver(h, 5, 3, 3);
    var r = castAt(h, p, 90f, g("rainfall"), g("fire"));
    h.assertTrue(r.success(), "conjurou: " + r.message());
    h.runAfterDelay(2, () -> {
      h.assertTrue(open.isOnFire(), "sem teto, com Fogo, deveria pegar fogo");
      h.assertTrue(!roofed.isOnFire(), "com teto, nao pega fogo");
      h.assertTrue(!Wetness.isSoaked(open), "com Fogo a gota nao molha");
      Zones.clearFor(p.getUUID());
      h.succeed();
    });
  }

  /** Dentro de casa a nuvem desce ate 1 bloco abaixo do teto e a chuva cai la dentro (nao falha). */
  @GameTest(template = "empty", batch = "rainfall_indoors", timeoutTicks = 80)
  public static void indoorsTheCloudDropsBelowTheRoof(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "damage");
    for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) h.setBlock(new BlockPos(x, 4, z), Blocks.STONE);
    var inside = rainPig(h, 3, 6);
    float before = inside.getHealth();
    var r = castAt(h, p, 90f, g("rainfall"), g("damage", "amount", 1.0));
    h.assertTrue(r.success(), "dentro de casa a Chuva nao deveria falhar: " + r.message());
    h.runAfterDelay(2, () -> {
      h.assertTrue(inside.getHealth() < before, "a nuvem desce ate o teto e chove la dentro (vida " + inside.getHealth() + ")");
      Zones.clearFor(p.getUUID());
      h.succeed();
    });
  }

  /** Mirando no ceu vazio, nao ha chao: falha sem gastar mana. */
  @GameTest(template = "empty", batch = "rainfall_ground", timeoutTicks = 40)
  public static void noGroundMeansNoRainAndNoMana(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, -90f, "rainfall", "damage");
    var r = castAt(h, p, -90f, g("rainfall"), g("damage", "amount", 1.0));
    h.assertTrue(!r.success(), "mirar no ceu nao deveria conjurar a Chuva");
    h.assertTrue("message.arcane.rainfall.needs_ground".equals(r.message()), "mensagem de chao: " + r.message());
    h.assertTrue(r.manaSpent() == 0, "falha antes da mana (gastou " + r.manaSpent() + ")");
    h.succeed();
  }

  /** O Zona define a duracao da chuva; o intervalo nunca passa de 1 pulso por segundo. */
  @GameTest(template = "empty")
  public static void zoneSetsTheDurationButNotThePulseRate(GameTestHelper h) {
    var plan = InscriptionCompiler.compile(new Inscription(List.of(g("rainfall"), g("zone", "seconds", 2.0, "interval", 0.5), g("damage"))));
    var params = plan.delivery().parameters();
    h.assertTrue(params.get("zone_seconds") == 2.0, "a Zona troca os segundos da Chuva (" + params.get("zone_seconds") + ")");
    h.assertTrue(params.get("zone_interval") == 1.0, "a Chuva nao acelera com intervalo menor (" + params.get("zone_interval") + ")");
    var plain = InscriptionCompiler.compile(new Inscription(List.of(g("rainfall"), g("damage"))));
    h.assertTrue(plain.delivery().parameters().get("zone_seconds") == 6.0, "sem Zona, a Chuva dura 6 s");
    h.assertTrue(Zones.zoneable(plain), "a Chuva sozinha ja e uma zona");
    h.succeed();
  }

  /** Custo: como Aura + Zona de 6 s, pelo mesmo multiplicador de zona; a Chuva e 1 de mana mais barata (forma 3, Aura 4). */
  @GameTest(template = "empty")
  public static void rainCostsLikeAuraWithZoneMinusItsForm(GameTestHelper h) {
    var rain = InscriptionCompiler.compile(new Inscription(List.of(g("rainfall"), g("zone", "seconds", 6.0), g("fire"))));
    var aura = InscriptionCompiler.compile(new Inscription(List.of(g("aura"), g("zone", "seconds", 6.0), g("fire"))));
    int diff = aura.baseManaCost() - rain.baseManaCost();
    h.assertTrue(rain.baseManaCost() > 0, "a Chuva tem custo");
    h.assertTrue(diff >= 1 && diff <= 2, "Chuva deve custar 1 a 2 de mana a menos que Aura + Zona (" + rain.baseManaCost() + " x " + aura.baseManaCost() + ")");
    h.succeed();
  }

  /**
   * A nuvem e desenhada no cliente: cada conjuracao manda UM inicio (nao um por pulso) e, quando a zona acaba, UM fim.
   * Os pulsos de 1 s continuam (3 pulsos ate o tick 45) e nao mandam nem anel nem pacote. Lote proprio: o contador e global.
   */
  @GameTest(template = "empty", batch = "rainfall_cloud_packet", timeoutTicks = 200)
  public static void rainfallSendsOneCloudStartPerCast(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "damage");
    var pig = rainPig(h, 3, 6);
    float before = pig.getHealth();
    int starts = ModNetwork.rainCloudStarts(), ends = ModNetwork.rainCloudEnds();
    var r = castAt(h, p, 90f, g("rainfall"), g("damage", "amount", 1.0));
    h.assertTrue(r.success(), "conjurou: " + r.message());
    h.assertTrue(ModNetwork.rainCloudStarts() == starts + 1, "um inicio de nuvem na conjuracao (" + (ModNetwork.rainCloudStarts() - starts) + ")");
    h.assertTrue(ModNetwork.rainCloudEnds() == ends, "o fim so vem quando a zona acaba");
    h.runAfterDelay(45, () -> {
      h.assertTrue(pig.getHealth() == before - 3, "os 3 pulsos continuam (vida " + pig.getHealth() + ")");
      h.assertTrue(ModNetwork.rainCloudStarts() == starts + 1, "os pulsos nao mandam outro inicio (" + (ModNetwork.rainCloudStarts() - starts) + ")");
      h.assertTrue(ModNetwork.rainCloudEnds() == ends, "ainda chovendo, sem fim");
    });
    h.runAfterDelay(140, () -> {
      h.assertTrue(Zones.activeFor(p.getUUID()) == 0, "a zona acabou");
      h.assertTrue(ModNetwork.rainCloudStarts() == starts + 1, "um inicio no total (" + (ModNetwork.rainCloudStarts() - starts) + ")");
      h.assertTrue(ModNetwork.rainCloudEnds() == ends + 1, "um fim quando a zona acaba (" + (ModNetwork.rainCloudEnds() - ends) + ")");
      h.succeed();
    });
  }

  /** O id da nuvem e o mesmo na conjuracao e no fim da zona, e muda com o conjurador e com o lugar. */
  @GameTest(template = "empty")
  public static void rainCloudIdMatchesBetweenStartAndEnd(GameTestHelper h) {
    var who = java.util.UUID.randomUUID();
    var at = new net.minecraft.world.phys.Vec3(10.25, 64.0, -3.5);
    h.assertTrue(RainfallFormHandler.cloudId(who, at) == RainfallFormHandler.cloudId(who, new net.minecraft.world.phys.Vec3(10.25, 64.0, -3.5)), "mesmo id para a mesma zona");
    h.assertTrue(RainfallFormHandler.cloudId(who, at) != RainfallFormHandler.cloudId(who, at.add(5, 0, 0)), "outro lugar, outro id");
    h.assertTrue(RainfallFormHandler.cloudId(who, at) != RainfallFormHandler.cloudId(java.util.UUID.randomUUID(), at), "outro conjurador, outro id");
    h.succeed();
  }

  /** Chuva + Fogo na mesma area: a Nuvem de Vapor nasce (o gatilho form_element agora vale de verdade). */
  @GameTest(template = "empty", batch = "rainfall_vapor", timeoutTicks = 60)
  public static void rainWithFireRaisesTheVaporCloud(GameTestHelper h) {
    floor(h);
    ReactionZones.clearAll();
    var p = looker(h, 3, 3, 90f, "rainfall", "fire");
    var r = castAt(h, p, 90f, g("rainfall"), g("fire"));
    h.assertTrue(r.success(), "conjurou: " + r.message());
    h.runAfterDelay(2, () -> {
      h.assertTrue(ReactionZones.count(h.getLevel()) >= 1, "Chuva + Fogo deveria levantar a Nuvem de Vapor (" + ReactionZones.count(h.getLevel()) + ")");
      ReactionZones.clearAll();
      Zones.clearFor(p.getUUID());
      h.succeed();
    });
  }
}
