package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.execution.Phase4Service;
import com.arcane.inscribing.InscribingService;
import com.arcane.inscribing.InscriptionAnchor;
import com.arcane.inscribing.WorldInscriptionIndex;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Teste em jogo de 30 nov (Everton): o Dissipar nao desarmava nem destruia os desenhos da Pena no mundo, e o Condutor
 * nunca foi visto atraindo um raio. Estes testes reproduzem o caso real: Dissipar conjurado sobre um bloco desenhado
 * (com e sem Persistencia) e o raio do glifo Trovao (nao um raio criado a mao) caindo perto de um Condutor posto numa
 * criatura, num jogador e num bloco. Lotes proprios: o indice de desenhos e o registro de condutores sao globais.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class DispelWorldGameTests extends GameTestSupport {

  private static final BlockPos DRAWN = new BlockPos(3, 1, 4);

  /** Desenho de armadilha na face de cima do bloco: "Eu + (Persistencia) + Dano 1", disparado por sinal de redstone. */
  private static InscriptionAnchor trap(GameTestHelper h, boolean persistent) {
    List<GlyphInstance> glyphs = new ArrayList<>(List.of(g("self")));
    if (persistent) glyphs.add(g("persistence"));
    glyphs.add(g("damage", "amount", 1.0));
    ResourceLocation ink = new ResourceLocation("arcane", "common");
    Inscription spell = new Inscription(glyphs, new com.arcane.inscription.InscriptionMetadata("", ink,
        new ResourceLocation("arcane", "arcane_pen"), 1.0, java.util.Optional.empty(), h.getLevel().getGameTime(),
        com.arcane.inscription.InscriptionSourceKind.WORLD));
    h.setBlock(DRAWN, Blocks.STONE);
    InscriptionAnchor anchor = new InscriptionAnchor(h.absolutePos(DRAWN), spell, InscribingService.TRIGGER_ON_SIGNAL, ink, Direction.UP);
    WorldInscriptionIndex.get(h.getLevel()).put(anchor);
    return anchor;
  }

  /** Com Persistencia: Toque + Dissipar no bloco desarma o desenho; ele nao dispara e volta depois do tempo. */
  @GameTest(template = "empty", batch = "isolated_dispel_world_persistent")
  public static void dispelOnADrawnBlockDisarmsAPersistentDrawing(GameTestHelper h) {
    floor(h);
    WorldInscriptionIndex index = WorldInscriptionIndex.get(h.getLevel());
    index.clearAll();
    Pig caster = pig(h, 3, 1);
    InscriptionAnchor anchor = trap(h, true);
    long now = h.getLevel().getGameTime();
    cast(h, caster, g("touch"), g("dispel"));
    BlockPos abs = h.absolutePos(DRAWN);
    h.assertTrue(index.at(abs).size() == 1, "o desenho com Persistencia continua no bloco");
    h.assertTrue(index.isDormant(anchor, now), "e esta desarmado");
    // Desarmado: o sinal de redstone nao dispara a armadilha.
    float before = caster.getHealth();
    h.setBlock(new BlockPos(4, 1, 4), Blocks.REDSTONE_BLOCK);
    InscribingService.tickWorld(h.getLevel(), false);
    h.assertTrue(caster.getHealth() >= before, "desarmado, o desenho nao dispara (vida " + caster.getHealth() + ")");
    // Ainda desarmado no meio do tempo (config dispelDisarmSeconds, padrao 60 s)
    h.assertTrue(index.isDormant(anchor, now + 600), "ainda desarmado aos 30 s");
    // Depois do tempo volta sozinho e dispara de novo com o sinal.
    h.assertTrue(!index.isDormant(anchor, now + 60 * 20 + 1), "volta depois do tempo");
    h.assertTrue(index.dormantCount() == 0, "nada mais desarmado");
    InscribingService.tickWorld(h.getLevel(), false);
    h.assertTrue(caster.getHealth() < before, "de volta, o desenho dispara (vida " + caster.getHealth() + ")");
    index.clearAll();
    h.succeed();
  }

  /** Sem Persistencia: o Dissipar no bloco destroi o desenho. */
  @GameTest(template = "empty", batch = "isolated_dispel_world_plain")
  public static void dispelOnADrawnBlockDestroysADrawingWithoutPersistence(GameTestHelper h) {
    floor(h);
    WorldInscriptionIndex index = WorldInscriptionIndex.get(h.getLevel());
    index.clearAll();
    Pig caster = pig(h, 3, 1);
    trap(h, false);
    cast(h, caster, g("touch"), g("dispel"));
    h.assertTrue(index.at(h.absolutePos(DRAWN)).isEmpty(), "o desenho sem Persistencia sumiu");
    index.clearAll();
    h.succeed();
  }

  /** Dissipar em area (Aura) tambem pega o desenho do bloco; o po solvente ainda apaga o desenho desarmado. */
  @GameTest(template = "empty", batch = "isolated_dispel_world_aura")
  public static void dispelAuraDisarmsDrawingsAndSolventStillErasesThem(GameTestHelper h) {
    floor(h);
    WorldInscriptionIndex index = WorldInscriptionIndex.get(h.getLevel());
    index.clearAll();
    Pig caster = pig(h, 3, 1);
    InscriptionAnchor anchor = trap(h, true);
    cast(h, caster, g("aura", "radius", 5.0), g("dispel"));
    BlockPos abs = h.absolutePos(DRAWN);
    h.assertTrue(index.isDormant(anchor, h.getLevel().getGameTime()), "a Aura desarmou o desenho do bloco");
    h.assertTrue(InscribingService.dissolve(h.getLevel(), abs) == InscribingService.Dissolve.ERASED, "o solvente apaga o desenho desarmado");
    h.assertTrue(index.at(abs).isEmpty() && index.dormantCount() == 0, "nada sobra no bloco");
    index.clearAll();
    h.succeed();
  }

  /** O desarme sobrevive a salvar e carregar o mundo. */
  @GameTest(template = "empty", batch = "isolated_dispel_world_save")
  public static void disarmedDrawingSurvivesSaving(GameTestHelper h) {
    floor(h);
    WorldInscriptionIndex index = WorldInscriptionIndex.get(h.getLevel());
    index.clearAll();
    InscriptionAnchor anchor = trap(h, true);
    long now = h.getLevel().getGameTime();
    index.disarm(anchor.pos(), anchor.face(), now + 1200);
    WorldInscriptionIndex loaded = WorldInscriptionIndex.load(index.save(new net.minecraft.nbt.CompoundTag()));
    h.assertTrue(loaded.isDormant(anchor, now + 10), "desarmado depois de carregar");
    h.assertTrue(!loaded.isDormant(anchor, now + 1201), "e volta no tempo certo");
    index.clearAll();
    h.succeed();
  }

  // ---------------------------------------------------------------- Condutor com o raio do glifo Trovao

  /** Raios caidos na area do teste (ate 8 blocos acima do chao). */
  private static List<LightningBolt> bolts(GameTestHelper h) {
    AABB area = new AABB(h.absolutePos(new BlockPos(-2, -1, -2)), h.absolutePos(new BlockPos(9, 8, 9)));
    return h.getLevel().getEntitiesOfClass(LightningBolt.class, area);
  }

  private static void assertBoltAt(GameTestHelper h, Vec3 target, String what) {
    List<LightningBolt> found = bolts(h);
    h.assertTrue(!found.isEmpty(), "nenhum raio caiu");
    double best = Double.MAX_VALUE;
    for (LightningBolt b : found) best = Math.min(best, horizontal(b.position(), target));
    h.assertTrue(best < 1.0, "o raio do Trovao caiu " + what + " (a " + best + " blocos)");
  }

  private static double horizontal(Vec3 a, Vec3 b) {
    double dx = a.x - b.x, dz = a.z - b.z;
    return Math.sqrt(dx * dx + dz * dz);
  }

  /** Criatura condutora: o Trovao lancado por outra criatura a 5 blocos cai nela. */
  @GameTest(template = "empty", batch = "isolated_conductor_spell_creature")
  public static void thunderSpellIsDrawnToAConductingCreature(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    Pig conductor = pig(h, 1, 1);
    Pig thrower = pig(h, 5, 5);
    cast(h, conductor, g("self"), g("conduct"));
    Vec3 at = conductor.position();
    cast(h, thrower, g("self"), g("thunder"));
    assertBoltAt(h, at, "na criatura condutora");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** Jogador condutor: o Trovao cai nele; o Dissipar de outro (Aura) tira o condutor dele. */
  @GameTest(template = "empty", batch = "isolated_conductor_spell_player")
  public static void thunderSpellIsDrawnToAConductingPlayerAndDispelRemovesIt(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    var player = TestPlayers.add(h, learn(casterWith(h), "conduct", "thunder", "dispel"));
    cast(h, player, g("self"), g("conduct"));
    h.assertTrue(Phase4Service.conductorCount() == 1, "o jogador virou condutor");
    Vec3 at = player.position();
    Pig thrower = pig(h, 6, 6);
    cast(h, thrower, g("self"), g("thunder"));
    assertBoltAt(h, at, "no jogador condutor");
    cast(h, thrower, g("aura", "radius", 6.0), g("dispel"));
    h.assertTrue(Phase4Service.conductorCount() == 0, "o Dissipar tirou o condutor do jogador");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** Bloco condutor (posto por Toque + Condutor): o Trovao cai no bloco; Dissipar no bloco o tira. */
  @GameTest(template = "empty", batch = "isolated_conductor_spell_block")
  public static void thunderSpellIsDrawnToAConductingBlock(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    Pig caster = pig(h, 3, 1);
    h.setBlock(DRAWN, Blocks.STONE);
    cast(h, caster, g("touch"), g("conduct"));
    h.assertTrue(Phase4Service.conductorCount() == 1, "o bloco virou condutor");
    Pig thrower = pig(h, 6, 6);
    cast(h, thrower, g("self"), g("thunder"));
    assertBoltAt(h, Vec3.atCenterOf(h.absolutePos(DRAWN)), "no bloco condutor");
    cast(h, caster, g("touch"), g("dispel"));
    h.assertTrue(Phase4Service.conductorCount() == 0, "Dissipar no bloco tira o condutor");
    Phase4Service.clearAll();
    h.succeed();
  }

  /** Sem condutor, o Trovao cai onde foi mirado (controle: o desvio vem do Condutor). */
  @GameTest(template = "empty", batch = "isolated_conductor_spell_control")
  public static void thunderSpellFallsWhereAimedWithoutAConductor(GameTestHelper h) {
    floor(h);
    Phase4Service.clearAll();
    LivingEntity thrower = pig(h, 5, 5);
    Vec3 at = thrower.position();
    cast(h, thrower, g("self"), g("thunder"));
    assertBoltAt(h, at, "no proprio alvo");
    h.succeed();
  }
}
