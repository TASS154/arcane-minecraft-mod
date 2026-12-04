package com.arcane.restore;

import com.arcane.ArcaneMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Terreno original do mundo: o que a geracao da seed cria em cada posicao, antes de qualquer jogador ou magia.
 *
 * <p>Como funciona: um nivel reserva (mesma seed e mesmo gerador da dimensao, em pasta temporaria fora dos saves)
 * gera os chunks com o pipeline normal do Minecraft, incluindo estruturas. O nivel reserva roda numa thread propria
 * ({@link Worker}): o Minecraft bloqueia a thread que pede um chunk ate ele ficar pronto, entao nenhuma chamada ao
 * nivel reserva pode acontecer na thread do servidor. A thread do servidor so pede chunks (fila) e le os que ja
 * ficaram prontos; nunca espera. Enquanto um chunk nao esta pronto, {@link #original} devolve null ("desconhecido") e
 * o bloco vai para o diario, como antes. Nao toca no mundo real e nao salva nada la. O nivel reserva e fechado e
 * apagado quando o servidor para; passando do teto de chunks em config ({@code restoreScratchChunks}), os prontos
 * sao descartados e pedidos de novo depois.
 *
 * <p>Limitacao: o que o proprio mod coloca no mundo por codigo (ruinas, covis e camaras selados, criados ao carregar
 * o chunk) nao existe no nivel reserva; quando destruido, conta como construcao de jogador e vai para o diario.
 */
public final class NaturalTerrain {
  private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

  /** Nivel reserva de uma dimensao. Tudo que toca o nivel roda na thread do {@link Worker}. */
  private static final class Worker implements Runnable {
    final ServerLevel real;
    final Thread thread;
    /** Chunks pedidos (na fila ou prontos). Escrito pela thread do servidor, limpo pelo worker. */
    final Set<Long> requested = ConcurrentHashMap.newKeySet();
    /** Chunks prontos. Escrito so pelo worker; lido pela thread do servidor. */
    final Map<Long, ChunkAccess> ready = new ConcurrentHashMap<>();
    final LinkedBlockingQueue<Long> queue = new LinkedBlockingQueue<>();
    volatile boolean stopping;
    volatile boolean failed;
    /** Medicao: chunks gerados, tempo total e o mais lento (ms). */
    final java.util.concurrent.atomic.AtomicLong generated = new java.util.concurrent.atomic.AtomicLong();
    final java.util.concurrent.atomic.AtomicLong totalMs = new java.util.concurrent.atomic.AtomicLong();
    volatile long slowestMs;

    Worker(ServerLevel real) {
      this.real = real;
      this.thread = new Thread(this, "arcane-restore-terreno");
      this.thread.setDaemon(true);
    }

    /** Thread do servidor: pede o chunk se ainda nao foi pedido. Nunca espera. */
    void request(long key) {
      if (requested.add(key)) queue.add(key);
    }

    @Override
    public void run() {
      ServerLevel level;
      Path root;
      LevelStorageAccess storage;
      try {
        root = Files.createTempDirectory("arcane-restore-");
        LevelStorageSource source = LevelStorageSource.createDefault(root);
        storage = source.createAccess("terreno");
        MinecraftServer server = real.getServer();
        var stems = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM);
        LevelStem stem = stems.get(real.dimension().location());
        if (stem == null) throw new IOException("sem LevelStem para " + real.dimension().location());
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(ArcaneMod.MODID, "restore_terreno"));
        level = new ServerLevel(server, server, storage,
            new DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()),
            key, stem, QUIET, false, real.getSeed(), List.of(), false, new RandomSequences(real.getSeed()));
      } catch (IOException | RuntimeException e) {
        failed = true;
        LOG.warn("Restaurar: nivel reserva do terreno indisponivel em {}: {}", real.dimension().location(), e.toString());
        return;
      }
      try {
        while (!stopping) {
          Long key;
          try {
            key = queue.poll(100, TimeUnit.MILLISECONDS);
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
          }
          if (key == null) continue;
          int cx = ChunkPos.getX(key), cz = ChunkPos.getZ(key);
          try {
            // roda aqui, na thread do worker: o bloqueio do Minecraft processa as tarefas do proprio worker
            long t0 = System.nanoTime();
            ChunkAccess chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, true);
            long ms = (System.nanoTime() - t0) / 1_000_000;
            generated.incrementAndGet();
            totalMs.addAndGet(ms);
            if (ms > slowestMs) slowestMs = ms;
            if (chunk == null) { requested.remove(key); continue; }
            if (ready.size() >= com.arcane.config.ArcaneConfig.RESTORE_SCRATCH_CHUNKS.get()) {
              // passou do teto: descarta os prontos (serao pedidos de novo quando preciso)
              ready.clear();
              requested.clear();
              requested.add(key);
            }
            ready.put(key, chunk);
          } catch (RuntimeException e) {
            requested.remove(key);
            LOG.warn("Restaurar: nao consegui gerar o terreno do chunk {},{}: {}", cx, cz, e.toString());
          }
        }
      } finally {
        try {
          level.close();
          storage.close();
        } catch (IOException | RuntimeException e) {
          LOG.warn("Restaurar: falha ao fechar o nivel reserva: {}", e.toString());
        } finally {
          deleteTree(root);
        }
      }
    }
  }

  /** Sem progresso de carregamento: o nivel reserva nao tem jogadores. */
  private static final ChunkProgressListener QUIET = new ChunkProgressListener() {
    @Override public void updateSpawnPos(ChunkPos pos) {}
    @Override public void onStatusChange(ChunkPos pos, ChunkStatus status) {}
    @Override public void start() {}
    @Override public void stop() {}
  };

  /** Um nivel reserva por dimensao. Acessado so pela thread do servidor. */
  private static final Map<ResourceKey<Level>, Worker> WORKERS = new HashMap<>();
  /** Dimensoes em que o nivel reserva falhou (nao tenta de novo a cada bloco). */
  private static final Set<ResourceKey<Level>> FAILED = new java.util.HashSet<>();

  private NaturalTerrain() {}

  /**
   * Estado que a geracao cria na posicao, ou null se ainda nao se sabe (o chunk esta sendo gerado no nivel reserva,
   * ou o nivel reserva nao pode ser usado). Nesses casos o bloco vai para o diario. Nunca espera.
   */
  public static BlockState original(ServerLevel real, BlockPos pos) {
    Worker w = workerFor(real);
    if (w == null) return null;
    long key = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
    ChunkAccess chunk = w.ready.get(key);
    if (chunk == null) {
      w.request(key);
      return null;
    }
    return chunk.getBlockState(pos);
  }

  /** O bloco que estava em {@code pos} (antes da magia) e o que a seed cria la: terreno natural. */
  public static boolean isNatural(ServerLevel real, BlockPos pos, BlockState before) {
    BlockState orig = original(real, pos);
    return orig != null && orig == before;
  }

  /** Quantos chunks do terreno ja estao prontos nesta dimensao (testes). */
  public static int readyChunks(ServerLevel real) {
    Worker w = WORKERS.get(real.dimension());
    return w == null ? 0 : w.ready.size();
  }

  /** Medicao do nivel reserva desta dimensao: "chunks N, media X ms, mais lento Y ms" (testes e depuracao). */
  public static String stats(ServerLevel real) {
    Worker w = WORKERS.get(real.dimension());
    if (w == null) return "sem nivel reserva";
    long n = w.generated.get();
    return "chunks " + n + ", media " + (n == 0 ? 0 : w.totalMs.get() / n) + " ms, mais lento " + w.slowestMs + " ms, prontos " + w.ready.size();
  }

  /** Para os niveis reserva e apaga as pastas temporarias (ao parar o servidor). Nao espera a thread terminar. */
  public static void close() {
    for (Worker w : WORKERS.values()) w.stopping = true;
    WORKERS.clear();
    FAILED.clear();
  }

  private static Worker workerFor(ServerLevel real) {
    ResourceKey<Level> key = real.dimension();
    Worker w = WORKERS.get(key);
    if (w != null) return w.failed ? null : w;
    if (FAILED.contains(key)) return null;
    w = new Worker(real);
    WORKERS.put(key, w);
    w.thread.start();
    return w;
  }

  private static void deleteTree(Path root) {
    try (var walk = Files.walk(root)) {
      walk.sorted(Comparator.reverseOrder()).forEach(p -> {
        try { Files.deleteIfExists(p); } catch (IOException ignored) { /* pasta temporaria: o SO limpa depois */ }
      });
    } catch (IOException ignored) {
      // nada a apagar
    }
  }
}
