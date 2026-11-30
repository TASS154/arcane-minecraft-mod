package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.restore.BlockJournal;
import com.arcane.restore.JournalData;
import com.arcane.restore.NaturalTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Restaurar hibrido: terreno natural volta pela seed (sem teto de quantidade) e so construcoes de jogador vao para o
 * diario (com teto). O terreno original carrega de forma assincrona (nunca bloqueia o servidor), entao cada teste
 * espera os chunks ficarem prontos ({@link #ready}) antes de classificar blocos. Os testes trabalham em coordenadas
 * absolutas longe da arena, em chunks que nenhum outro teste usa.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class HybridRestoreGameTests {
  /** Ponto longe das arenas dos outros testes (coordenadas absolutas). */
  private static final int X = 3000, Z = 3000;
  /** Quantos ticks esperar, no maximo, pelos chunks do terreno original. */
  private static final int TRIES = 200;

  private static ServerLevel lvl(GameTestHelper h) { return h.getLevel(); }

  /** Roda {@code body} quando o terreno original de todas as posicoes estiver pronto; falha se nao ficar. */
  private static void ready(GameTestHelper h, ServerLevel level, List<BlockPos> ps, Runnable body, int left) {
    boolean all = true;
    for (BlockPos p : ps) if (NaturalTerrain.original(level, p) == null) { all = false; break; }
    if (all) { body.run(); return; }
    if (left <= 0) { h.fail("o terreno original nao ficou pronto a tempo"); return; }
    h.runAfterDelay(1, () -> ready(h, level, ps, body, left - 1));
  }

  /** Primeiro bloco natural solido na coluna (descendo a partir de y), ou null. Chamar so com o chunk pronto. */
  private static BlockPos naturalSolidInColumn(ServerLevel level, int x, int z, int fromY, int toY) {
    for (int y = fromY; y >= toY; y--) {
      BlockPos p = new BlockPos(x, y, z);
      BlockState orig = NaturalTerrain.original(level, p);
      if (orig != null && !orig.isAir() && orig == level.getBlockState(p)) return p;
    }
    return null;
  }

  @GameTest(template = "empty", timeoutTicks = 600, batch = "hybrid_restore_1")
  public static void regeneratedTerrainMatchesTheWorldWhereUntouched(GameTestHelper h) {
    ServerLevel level = lvl(h);
    // um chunk que nenhum teste mexe: o que a seed cria aqui tem que ser igual ao que o mundo tem
    int cx = (X >> 4) + 4, cz = (Z >> 4) + 4;
    level.getChunk(cx, cz);
    ready(h, level, List.of(new BlockPos(cx << 4, 0, cz << 4)), () -> {
      long compared = 0, different = 0;
      for (int x = cx << 4; x < (cx << 4) + 16; x++) {
        for (int z = cz << 4; z < (cz << 4) + 16; z++) {
          for (int y = -60; y < 120; y++) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState orig = NaturalTerrain.original(level, p);
            h.assertTrue(orig != null, "o terreno original existe em " + p);
            compared++;
            if (orig != level.getBlockState(p)) different++;
          }
        }
      }
      // estruturas que o proprio mod coloca por codigo (ruinas, covis) nao existem no nivel reserva: fracao pequena
      h.assertTrue(different * 100 <= compared, "terreno regenerado bate com o mundo (" + different + " de " + compared + " diferentes)");
      h.succeed();
    }, TRIES);
  }

  @GameTest(template = "empty", timeoutTicks = 600, batch = "hybrid_restore_2")
  public static void destroyedNaturalTerrainGoesToTheLogNotTheDiary(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    BlockPos column = new BlockPos(X + 2, -20, Z + 2);
    ready(h, level, List.of(column), () -> {
      BlockPos p = naturalSolidInColumn(level, X + 2, Z + 2, -20, -60);
      h.assertTrue(p != null, "achei terreno natural para o teste");
      BlockState original = level.getBlockState(p);
      BlockJournal.destroy(level, p, null);
      h.assertTrue(level.getBlockState(p).isAir(), "o bloco natural foi destruido");
      h.assertTrue(BlockJournal.size(level) == 0, "terreno natural nao entra no diario (" + BlockJournal.size(level) + ")");
      h.assertTrue(BlockJournal.naturalSize(level) == 1, "a posicao natural foi guardada (" + BlockJournal.naturalSize(level) + ")");
      int n = BlockJournal.restore(level, Vec3.atCenterOf(p), 3, 256);
      BlockJournal.flush(level);
      h.assertTrue(n == 1, "o Restaurar pegou o bloco natural (" + n + ")");
      h.assertTrue(level.getBlockState(p) == original, "voltou exatamente como a seed cria");
      BlockJournal.clear(level);
      h.succeed();
    }, TRIES);
  }

  @GameTest(template = "empty", timeoutTicks = 600, batch = "hybrid_restore_3")
  public static void playerBuiltBlocksStillGoToTheCappedDiary(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    BlockPos p = new BlockPos(X + 3, 250, Z + 3); // ar gerado pela seed, longe do solo
    ready(h, level, List.of(p), () -> {
      h.assertTrue(NaturalTerrain.original(level, p).isAir(), "a posicao e ar na geracao");
      level.setBlock(p, Blocks.STONE.defaultBlockState(), 3); // construcao de jogador
      BlockJournal.destroy(level, p, null);
      h.assertTrue(BlockJournal.size(level) == 1, "construcao de jogador entra no diario (" + BlockJournal.size(level) + ")");
      h.assertTrue(BlockJournal.naturalSize(level) == 0, "e nao conta como natural");
      BlockJournal.restore(level, Vec3.atCenterOf(p), 3, 256);
      BlockJournal.flush(level);
      h.assertTrue(level.getBlockState(p).is(Blocks.STONE), "o Restaurar devolve a construcao");
      BlockJournal.clear(level);
      h.succeed();
    }, TRIES);
  }

  @GameTest(template = "empty", timeoutTicks = 900, batch = "hybrid_restore_4")
  public static void bigCraterOfNaturalBlocksComesBackWholeAndSkipsTheCap(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    List<BlockPos> chunkProbes = List.of(new BlockPos(X + 100, -10, Z + 100), new BlockPos(X + 119, -10, Z + 119),
        new BlockPos(X + 100, -10, Z + 119), new BlockPos(X + 119, -10, Z + 100));
    ready(h, level, chunkProbes, () -> {
      int cap = com.arcane.config.ArcaneConfig.RESTORE_JOURNAL_CAP.get();
      // um bloco de pedra/deepslate de 20 x 20 x 20 (8.000 blocos), todos naturais e intactos
      List<BlockPos> dug = new ArrayList<>();
      for (int x = X + 100; x < X + 120; x++)
        for (int z = Z + 100; z < Z + 120; z++)
          for (int y = -20; y < 0; y++) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState orig = NaturalTerrain.original(level, p);
            if (orig == null || !(orig.is(Blocks.STONE) || orig.is(Blocks.DEEPSLATE))) continue;
            if (level.getBlockState(p) != orig) continue;
            dug.add(p);
          }
      h.assertTrue(dug.size() > cap, "a cratera tem mais blocos que o teto do diario (" + dug.size() + " > " + cap + ")");
      for (BlockPos p : dug) BlockJournal.destroy(level, p, null);
      h.assertTrue(BlockJournal.size(level) == 0, "nenhum bloco natural no diario (" + BlockJournal.size(level) + ")");
      h.assertTrue(BlockJournal.naturalSize(level) == dug.size(), "todos guardados como natural (" + BlockJournal.naturalSize(level) + ")");
      int n = BlockJournal.restore(level, Vec3.atCenterOf(new BlockPos(X + 110, -10, Z + 110)), 40, 100_000);
      BlockJournal.flush(level);
      h.assertTrue(n == dug.size(), "a cratera inteira volta (" + n + " de " + dug.size() + ")");
      long wrong = dug.stream().filter(p -> level.getBlockState(p).isAir()).count();
      h.assertTrue(wrong == 0, "nenhum bloco ficou vazio (faltam " + wrong + ")");
      BlockJournal.clear(level);
      h.succeed();
    }, TRIES);
  }

  @GameTest(template = "empty", timeoutTicks = 600, batch = "hybrid_restore_5")
  public static void restoreNeverOverwritesABuildOnANaturalSpot(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    ready(h, level, List.of(new BlockPos(X + 40, -20, Z + 40)), () -> {
      BlockPos p = naturalSolidInColumn(level, X + 40, Z + 40, -20, -60);
      h.assertTrue(p != null, "achei terreno natural para o teste");
      BlockJournal.destroy(level, p, null);
      level.setBlock(p, Blocks.OAK_PLANKS.defaultBlockState(), 3); // alguem construiu ali depois
      int n = BlockJournal.restore(level, Vec3.atCenterOf(p), 3, 256);
      BlockJournal.flush(level);
      h.assertTrue(n == 0, "nada volta por cima da construcao (" + n + ")");
      h.assertTrue(level.getBlockState(p).is(Blocks.OAK_PLANKS), "a construcao foi preservada");
      BlockJournal.clear(level);
      h.succeed();
    }, TRIES);
  }

  @GameTest(template = "empty", timeoutTicks = 600, batch = "hybrid_restore_6")
  public static void naturalLogSurvivesASaveAndLoad(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    ready(h, level, List.of(new BlockPos(X + 60, -20, Z + 60)), () -> {
      BlockPos p = naturalSolidInColumn(level, X + 60, Z + 60, -20, -60);
      h.assertTrue(p != null, "achei terreno natural para o teste");
      BlockJournal.destroy(level, p, null);
      CompoundTag saved = JournalData.of(level).save(new CompoundTag());
      JournalData loaded = JournalData.load(level, saved);
      h.assertTrue(loaded.naturalCount() == 1, "a posicao natural sobrevive a salvar e carregar (" + loaded.naturalCount() + ")");
      BlockJournal.clear(level);
      h.succeed();
    }, TRIES);
  }
}
