package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.block.HydraSealBlock;
import com.arcane.config.ArcaneConfig;
import com.arcane.entity.HydraEntity;
import com.arcane.registry.ModBlocks;
import com.arcane.registry.ModEntities;
import com.arcane.world.HydraLairs;
import com.arcane.world.RuinWave;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Portao da Hidra (QA rodada 2 item 3, aprovado): antes do primeiro Guardiao de Ruina cair no mundo, a Hidra nao
 * pode ser ferida e os selos sao indestrutiveis; ao cair, a onda abre o portao (uma vez) e os selos viram quebraveis.
 * Mexe no estado global do mundo (o portao), por isso tem lotes proprios e cada teste fixa o portao no comeco.
 * NAO visto em jogo.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class HydraGateGameTests extends GameTestSupport {

  static void shut(GameTestHelper h) { HydraLairs.setGateForTests(h.getLevel(), false); }

  /** Antes do Guardiao: a Hidra nao sofre dano de magia nem de pancada; depois de aberto, sofre. */
  @GameTest(template = "empty", batch = "hydra_gate_1", timeoutTicks = 60)
  public static void hydraIsUnhurtBeforeTheGuardianFalls(GameTestHelper h) {
    floor(h);
    shut(h);
    var level = h.getLevel();
    h.assertTrue(!HydraLairs.gateOpen(level), "o portao comeca fechado");
    var hydra = h.spawnWithNoFreeWill(ModEntities.HYDRA.get(), new BlockPos(2, 1, 2));
    hydra.setStage(1);
    hydra.setSealMask(0);
    float hp = hydra.getHealth();
    boolean magic = hydra.hurt(level.damageSources().magic(), 30f);
    boolean generic = hydra.hurt(level.damageSources().generic(), 30f);
    h.assertTrue(!magic && !generic, "portao fechado: hurt devolve falso");
    h.assertTrue(hydra.getHealth() == hp, "portao fechado: a Hidra nao e ferida (" + hydra.getHealth() + " de " + hp + ")");
    HydraLairs.setGateForTests(level, true);
    hydra.invulnerableTime = 0;
    hydra.hurt(level.damageSources().magic(), 10f);
    h.assertTrue(hydra.getHealth() < hp, "portao aberto: a Hidra pode ser ferida");
    hydra.discard();
    shut(h);
    h.succeed();
  }

  /** Selo: indestrutivel com o portao fechado (dureza negativa); liberado quando o portao abre e o selo carrega. */
  @GameTest(template = "empty", batch = "hydra_gate_2", timeoutTicks = 60)
  public static void sealIsIndestructibleUntilTheGateOpens(GameTestHelper h) {
    floor(h);
    shut(h);
    var level = h.getLevel();
    BlockPos seal = h.absolutePos(new BlockPos(3, 2, 3));
    level.setBlock(seal, ModBlocks.HYDRA_SEAL.get().defaultBlockState(), 3);
    h.assertTrue(level.getBlockState(seal).getValue(HydraSealBlock.OPEN) == false, "o selo nasce fechado");
    // fechado: a mineracao nao avanca (progresso zero, sem precisar de jogador)
    h.assertTrue(level.getBlockState(seal).getDestroyProgress(null, level, seal) == 0f, "fechado: a mineracao nao avanca");
    HydraLairs.setGateForTests(level, true);
    HydraLairs.syncSeal(level, seal);
    h.assertTrue(level.getBlockState(seal).getValue(HydraSealBlock.OPEN), "portao aberto: o selo carregado abre");
    level.setBlock(seal, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    shut(h);
    h.succeed();
  }

  /** O primeiro Guardiao que cai abre o portao; um segundo Guardiao nao repete a onda. */
  @GameTest(template = "empty", batch = "hydra_gate_3", timeoutTicks = 60)
  public static void firstGuardianDeathOpensTheGateOnce(GameTestHelper h) {
    floor(h);
    shut(h);
    var level = h.getLevel();
    var guardian = RuinGuardianGameTests.guardian(h, 3, 3);
    guardian.die(level.damageSources().generic());
    h.assertTrue(HydraLairs.gateOpen(level), "o primeiro Guardiao morto abre o portao");
    h.assertTrue(RuinWave.onGuardianSlain(level, h.absoluteVec(new Vec3(3, 2, 3))) == 0, "a segunda morte nao repete a onda");
    shut(h);
    h.succeed();
  }

  /** A onda alcanca so os jogadores dentro do raio, e nao causa dano a ninguem. */
  @GameTest(template = "empty", batch = "hydra_gate_4", timeoutTicks = 60)
  public static void waveReachesNearbyPlayersAndNeverHurts(GameTestHelper h) {
    floor(h);
    shut(h);
    var level = h.getLevel();
    Vec3 at = h.absoluteVec(new Vec3(3.5, 1, 3.5));
    ServerPlayer near = TestPlayers.add(h, casterWith(h));
    near.moveTo(at.x + 2, at.y, at.z);
    ServerPlayer far = TestPlayers.add(h, casterWith(h));
    far.moveTo(at.x + 200, at.y, at.z);
    float hp = near.getHealth();
    double radius = ArcaneConfig.RUIN_WAVE_RADIUS.get();
    long expected = level.players().stream().filter(p -> p.position().distanceTo(at) <= radius).count();
    int reached = RuinWave.onGuardianSlain(level, at);
    h.assertTrue(reached >= 1 && reached == expected, "a onda alcanca quem esta no raio (" + reached + " de " + expected + ")");
    h.assertTrue(near.getHealth() == hp, "a onda nao causa dano");
    h.assertTrue(HydraLairs.gateOpen(level), "a onda abre o portao");
    shut(h);
    h.succeed();
  }

  /** Um Guardiao vivo (sem morrer) nao abre o portao: so a morte conta. */
  @GameTest(template = "empty", batch = "hydra_gate_5", timeoutTicks = 60)
  public static void livingGuardianKeepsTheGateShut(GameTestHelper h) {
    floor(h);
    shut(h);
    var level = h.getLevel();
    RuinGuardianGameTests.guardian(h, 3, 3);
    h.assertTrue(!HydraLairs.gateOpen(level), "um Guardiao vivo nao abre o portao");
    h.succeed();
  }
}
