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
  private static final int TRIES = 1200; // o nivel reserva chegou a levar 26 s num chunk com a suite rodando (medido em 3 dez)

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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_1")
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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_2")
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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_3")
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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_4")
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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_5")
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

  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_6")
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

  // ------------------------------------------------------------------ teste em jogo de 30 nov: cratera grande

  /** Esfera de raio {@code r} (blocos solidos, sem liquido) em volta de {@code c}, com o estado de agora. */
  private static java.util.Map<BlockPos, BlockState> sphere(ServerLevel level, BlockPos c, int r) {
    java.util.Map<BlockPos, BlockState> out = new java.util.LinkedHashMap<>();
    for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) {
      if (dx * dx + dy * dy + dz * dz > r * r) continue;
      BlockPos p = c.offset(dx, dy, dz);
      BlockState st = level.getBlockState(p);
      if (st.isAir() || !st.getFluidState().isEmpty()) continue;
      out.put(p, st);
    }
    return out;
  }

  /** Carrega e prende os chunks (sem jogador perto, eles descarregariam durante a espera; em jogo o jogador os prende). */
  private static void loadChunks(ServerLevel level, BlockPos c, int r, boolean forced) {
    for (int cx = (c.getX() - r) >> 4; cx <= (c.getX() + r) >> 4; cx++)
      for (int cz = (c.getZ() - r) >> 4; cz <= (c.getZ() + r) >> 4; cz++) {
        level.getChunk(cx, cz);
        level.setChunkForced(cx, cz, forced);
      }
  }

  /** Espera {@code done} ficar verdadeiro (um tick por vez); roda {@code body} com quantos ticks levou. */
  private static void waitFor(GameTestHelper h, java.util.function.BooleanSupplier done, java.util.function.IntConsumer body, int waited, int left, String what) {
    if (done.getAsBoolean()) { body.accept(waited); return; }
    if (left <= 0) { h.fail("esperei demais: " + what); return; }
    h.runAfterDelay(1, () -> waitFor(h, done, body, waited + 1, left - 1, what));
  }

  /**
   * O caso do teste em jogo: cratera de raio 16 em terreno que o Restaurar nunca consultou. Antes, o terreno original
   * ainda nao estava pronto no momento da explosao, a cratera inteira ia para o diario e so os 4.096 mais novos
   * voltavam; o Restaurar tambem tinha teto de 1.024 blocos por conjuracao e devolvia 6 blocos por tick. Agora nada vai
   * para o diario, a cratera volta inteira numa conjuracao, e em poucos segundos.
   */
  @GameTest(template = "empty", timeoutTicks = 3000, batch = "hybrid_restore_crater16")
  public static void radius16CraterInFreshTerrainComesBackWhole(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    BlockPos c = new BlockPos(X + 500, -30, Z + 500); // chunks que nenhum outro teste usa: terreno original ainda frio
    loadChunks(level, c, 17, true);
    var before = sphere(level, c, 16);
    int count = before.size();
    h.assertTrue(count > 10_000, "a esfera tem blocos suficientes (" + count + ")");
    long t0 = System.nanoTime();
    for (BlockPos p : before.keySet()) BlockJournal.destroy(level, p, null);
    long destroyMs = (System.nanoTime() - t0) / 1_000_000;
    int diary = BlockJournal.diarySize(level);
    h.assertTrue(diary * 100 <= count, "o terreno natural nao vai para o diario com teto (" + diary + " de " + count + ")");
    h.assertTrue(BlockJournal.unclassified(level) + BlockJournal.naturalSize(level) + diary >= count * 99 / 100,
        "nenhuma destruicao se perde enquanto o terreno original carrega");
    waitFor(h, () -> BlockJournal.unclassified(level) == 0, classifyTicks -> {
      int nat = BlockJournal.naturalSize(level);
      // diagnostico: onde o terreno original difere do que havia no mundo
      int unknown = 0, differ = 0;
      StringBuilder samples = new StringBuilder();
      for (var e : before.entrySet()) {
        BlockState orig = NaturalTerrain.original(level, e.getKey());
        if (orig == null) { unknown++; continue; }
        if (orig != e.getValue()) {
          if (differ++ < 6) samples.append(" ").append(e.getKey().toShortString()).append(" mundo=").append(e.getValue()).append(" seed=").append(orig);
        }
      }
      System.out.println("[arcane-medida] cratera raio 16: classificar " + classifyTicks + " ticks; reserva: " + NaturalTerrain.stats(level)
          + "; desconhecidos " + unknown + ", diferentes " + differ + samples);
      h.assertTrue(nat * 100 >= count * 98, "quase tudo classificado como natural (" + nat + " de " + count + ")");
      int[] got = BlockJournal.restoreSplit(level, Vec3.atCenterOf(c), 16.5,
          com.arcane.config.ArcaneConfig.RESTORE_MAX_BLOCKS.get(), com.arcane.config.ArcaneConfig.RESTORE_NATURAL_MAX_BLOCKS.get());
      int picked = got[0] + got[1];
      h.assertTrue(picked * 100 >= count * 99, "uma conjuracao pega a cratera inteira (" + picked + " de " + count + ")");
      waitFor(h, () -> BlockJournal.pending(level) == 0 && BlockJournal.deferred(level) == 0, placeTicks -> {
        long back = before.entrySet().stream().filter(e -> level.getBlockState(e.getKey()) == e.getValue()).count();
        StringBuilder miss = new StringBuilder();
        before.entrySet().stream().filter(e -> level.getBlockState(e.getKey()) != e.getValue()).limit(8)
            .forEach(e -> miss.append(" ").append(e.getValue().getBlock()).append("->").append(level.getBlockState(e.getKey()).getBlock()));
        System.out.println("[arcane-medida] faltaram:" + miss);
        System.out.println("[arcane-medida] cratera raio 16: " + count + " blocos, destruir " + destroyMs + " ms, classificar "
            + classifyTicks + " ticks, natural " + nat + ", diario " + BlockJournal.size(level) + ", pegos " + picked
            + ", recolocar " + placeTicks + " ticks, voltaram " + back);
        h.assertTrue(back * 100 >= count * 99L, "a cratera voltou inteira (" + back + " de " + count + ")");
        h.assertTrue(placeTicks <= 400, "voltou em ate 20 s (" + placeTicks + " ticks)");
        BlockJournal.clear(level);
        loadChunks(level, c, 17, false);
        h.succeed();
      }, 0, 1200, "a fila do Restaurar esvaziar");
    }, 0, 1500, "o terreno original da cratera ficar pronto");
  }

  /** Restaurar logo depois da explosao, antes de o terreno original carregar: volta pelo estado de antes. */
  @GameTest(template = "empty", timeoutTicks = 1500, batch = "hybrid_restore_instant")
  public static void restoreRightAfterTheBlastBringsBackUnclassifiedBlocks(GameTestHelper h) {
    ServerLevel level = lvl(h);
    BlockJournal.clear(level);
    BlockPos c = new BlockPos(X + 800, -30, Z + 800);
    loadChunks(level, c, 7, true);
    var before = sphere(level, c, 6);
    for (BlockPos p : before.keySet()) BlockJournal.destroy(level, p, null);
    h.assertTrue(BlockJournal.unclassified(level) > 0, "o terreno original ainda nao estava pronto (" + BlockJournal.unclassified(level) + ")");
    int n = BlockJournal.restore(level, Vec3.atCenterOf(c), 7, 100_000);
    BlockJournal.flush(level);
    long back = before.entrySet().stream().filter(e -> level.getBlockState(e.getKey()) == e.getValue()).count();
    h.assertTrue(n >= before.size() * 99 / 100 && back * 100 >= before.size() * 99L, "voltou tudo na hora (" + back + " de " + before.size() + ", pegos " + n + ")");
    BlockJournal.clear(level);
    loadChunks(level, c, 7, false);
    h.succeed();
  }
}
