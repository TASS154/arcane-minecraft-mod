package com.arcane.restore;

import com.arcane.ArcaneMod;
import com.arcane.config.ArcaneConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Diario dos blocos que magias destruiram ou transformaram ha pouco (por dimensao, salvo com o mundo em {@link JournalData}),
 * usado pelo glifo Restaurar. Cada entrada guarda tambem quem destruiu (null quando a causa nao tem dono, como a cratera).
 * Cada entrada guarda o estado de antes e o estado em que a magia deixou a posicao: so se restaura se a posicao ainda estiver
 * nesse estado, para nunca sobrescrever uma construcao feita depois. Escavar nao entra.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID)
public final class BlockJournal {
  public record Entry(BlockPos pos, BlockState before, BlockState after, java.util.UUID author) {
    public Entry(BlockPos pos, BlockState before, BlockState after) { this(pos, before, after, null); }
  }

  /** Blocos ja escolhidos por um Restaurar, esperando a vez de voltar (alguns por tick, do mais novo para o mais antigo). */
  private static final Map<ResourceKey<Level>, java.util.ArrayDeque<Entry>> PENDING = new HashMap<>();

  /**
   * Destruidos antes de o terreno original do chunk ficar pronto (teste em jogo de 30 nov: numa area nova, a cratera
   * inteira caia no diario e estourava o teto de 4.096). Guardam o estado de antes; a cada tick, os que ja tem o
   * terreno original sao classificados (natural ou diario). Ate la, o Restaurar os devolve pelo estado de antes.
   */
  record Raw(BlockState before, BlockState after, java.util.UUID author, long tick) {}
  /** Posicoes naturais escolhidas por um Restaurar cujo terreno original ainda carrega: voltam quando ele ficar pronto. */
  private static final Map<ResourceKey<Level>, it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap> DEFERRED = new HashMap<>();
  /** Quantas posicoes sem classificar sao conferidas por tick. */
  private static final int CLASSIFY_PER_TICK = 32768;

  /** So para testes: forca o valor de blastDropsLoot sem mexer no arquivo de config (que o Forge recarrega do disco, com corrida). */
  private static volatile Boolean lootOverride;

  public static void overrideLootForTests(Boolean value) { lootOverride = value; }

  /** Valor efetivo de blastDropsLoot: o da config, salvo override de teste. */
  public static boolean dropsLoot() {
    Boolean o = lootOverride;
    return o != null ? o : ArcaneConfig.BLAST_DROPS_LOOT.get();
  }

  private BlockJournal() {}

  private static long window() { return ArcaneConfig.RESTORE_WINDOW_SECONDS.get() * 20L; }

  private static JournalLog<Entry> log(ServerLevel level) {
    return JournalData.of(level).log;
  }

  private static NaturalLog natural(ServerLevel level) {
    return JournalData.of(level).natural;
  }

  /** Registra uma alteracao ja feita: {@code before} e o estado de antes; o de depois e o que esta no mundo agora. */
  public static void record(ServerLevel level, BlockPos pos, BlockState before) {
    record(level, pos, before, null);
  }

  /** Como {@link #record(ServerLevel, BlockPos, BlockState)}, guardando quem destruiu. */
  public static void record(ServerLevel level, BlockPos pos, BlockState before, java.util.UUID author) {
    if (!ArcaneConfig.RESTORE_ENABLED.get() || before.isAir()) return;
    var key = ForgeRegistries.BLOCKS.getKey(before.getBlock());
    if (key != null && key.getNamespace().equals(ArcaneMod.MODID)) return; // nunca os blocos do proprio mod (barreiras, tracos, sinais)
    BlockState after = level.getBlockState(pos);
    if (after == before) return;
    BlockState original = NaturalTerrain.original(level, pos);
    if (original == null) {
      // terreno original do chunk ainda carregando: guarda com o estado de antes e classifica depois (sem ir ao diario)
      var raw = JournalData.of(level).raw;
      if (raw.size() < ArcaneConfig.RESTORE_UNCLASSIFIED_CAP.get() || raw.containsKey(pos.asLong())) {
        Raw old = raw.get(pos.asLong());
        // a mesma posicao mudada de novo: o "antes" continua sendo o primeiro (o que a magia tirou primeiro)
        raw.put(pos.asLong(), new Raw(old != null ? old.before() : before, after, author, level.getGameTime()));
        JournalData.of(level).setDirty();
        return;
      }
    } else if (original == before) {
      // terreno que a seed cria aqui: so a posicao vai para o log natural (sem teto), o estado vem da seed
      natural(level).add(pos.asLong(), level.getGameTime());
      JournalData.of(level).setDirty();
      return;
    }
    log(level).add(new Entry(pos.immutable(), before, after, author), level.getGameTime(), ArcaneConfig.RESTORE_JOURNAL_CAP.get(), window());
    JournalData.of(level).setDirty();
  }

  /**
   * Quebra um bloco por magia. Sem a config {@code blastDropsLoot} (padrao): nao solta item e entra no diario.
   * Com ela: solta item e NAO entra no diario (senao daria para pegar o loot e restaurar o bloco).
   */
  public static boolean destroy(ServerLevel level, BlockPos pos, Entity breaker) {
    if (dropsLoot()) return level.destroyBlock(pos, true, breaker);
    BlockState before = level.getBlockState(pos);
    boolean ok = level.destroyBlock(pos, false, breaker);
    if (ok) record(level, pos, before, breaker == null ? null : breaker.getUUID());
    return ok;
  }

  /** Estado do diario da dimensao (para testes e depuracao). */
  /** Entradas do diario, contando as que esperam o terreno original (que tambem contam no teto ao salvar). */
  public static int size(ServerLevel level) {
    return Math.min(ArcaneConfig.RESTORE_JOURNAL_CAP.get(), log(level).size() + JournalData.of(level).raw.size());
  }

  /** So as entradas ja classificadas como construcao (o diario com teto), sem as que esperam o terreno original. */
  public static int diarySize(ServerLevel level) { return log(level).size(); }

  /** Quantas posicoes de terreno natural estao guardadas nesta dimensao (testes e depuracao). */
  public static int naturalSize(ServerLevel level) { return natural(level).size(); }

  /** Quantas destruicoes esperam o terreno original para ser classificadas (testes e depuracao). */
  public static int unclassified(ServerLevel level) { return JournalData.of(level).raw.size(); }

  /** Quantas posicoes naturais escolhidas por um Restaurar esperam o terreno original (testes e depuracao). */
  public static int deferred(ServerLevel level) {
    var d = DEFERRED.get(level.dimension());
    return d == null ? 0 : d.size();
  }

  public static void clear(ServerLevel level) {
    log(level).clear();
    natural(level).clear();
    JournalData.of(level).setDirty();
    PENDING.remove(level.dimension());
    JournalData.of(level).raw.clear();
    DEFERRED.remove(level.dimension());
  }

  /**
   * Classifica ate {@code max} destruicoes cujo terreno original ja esta pronto: igual a seed vai para o log natural,
   * o resto para o diario. As que passaram da janela saem. Nunca espera chunk.
   */
  public static void classify(ServerLevel level, int max) {
    var raw = JournalData.of(level).raw;
    if (raw.isEmpty()) return;
    long now = level.getGameTime();
    long window = window();
    boolean dirty = false;
    int seen = 0;
    for (var it = raw.long2ObjectEntrySet().fastIterator(); it.hasNext() && seen < max; seen++) {
      var e = it.next();
      Raw r = e.getValue();
      if (now - r.tick() > window) { it.remove(); continue; }
      BlockPos p = BlockPos.of(e.getLongKey());
      BlockState original = NaturalTerrain.original(level, p);
      if (original == null) continue;
      // o iterador rapido reaproveita a entrada: nada de e.getLongKey() depois do remove (a chave muda)
      it.remove();
      dirty = true;
      if (original == r.before()) natural(level).add(p.asLong(), r.tick());
      else log(level).add(new Entry(p, r.before(), r.after(), r.author()), r.tick(), ArcaneConfig.RESTORE_JOURNAL_CAP.get(), window);
    }
    if (dirty) JournalData.of(level).setDirty();
  }

  /** Posicoes adiadas cujo terreno original ficou pronto entram na fila de recolocacao. */
  private static void resolveDeferred(ServerLevel level) {
    var d = DEFERRED.get(level.dimension());
    if (d == null || d.isEmpty()) return;
    long now = level.getGameTime();
    var queue = PENDING.computeIfAbsent(level.dimension(), k -> new java.util.ArrayDeque<>());
    int seen = 0;
    for (var it = d.long2LongEntrySet().fastIterator(); it.hasNext() && seen < CLASSIFY_PER_TICK; seen++) {
      var e = it.next();
      if (now - e.getLongValue() > window()) { it.remove(); continue; } // nunca ficou pronto: desiste
      BlockPos p = BlockPos.of(e.getLongKey());
      BlockState original = NaturalTerrain.original(level, p);
      if (original == null) continue;
      it.remove();
      queue.add(new Entry(p, original, null, null));
    }
    if (d.isEmpty()) DEFERRED.remove(level.dimension());
  }

  /** Entradas validas, da mais nova para a mais antiga (testes e a analise de quem destruiu). */
  public static List<Entry> entries(ServerLevel level) {
    List<Entry> out = new ArrayList<>();
    for (var s : log(level).live(level.getGameTime(), window())) out.add(s.value());
    return out;
  }

  /**
   * Recompõe, da mais nova para a mais antiga (assim pilhas de mudancas na mesma posicao se desfazem na ordem certa), ate
   * {@code maxBlocks} blocos dentro do raio, onde a posicao ainda estiver como a magia a deixou. Devolve quantos voltaram.
   */
  public static int restore(ServerLevel level, Vec3 center, double radius, int maxBlocks) {
    int[] r = restoreSplit(level, center, radius, maxBlocks, -1);
    return r[0] + r[1];
  }

  /**
   * Como {@link #restore}, com tetos separados: {@code maxBlocks} para o diario (construcoes) e {@code maxNatural} para
   * o terreno natural (incluindo o que ainda nao foi classificado). {@code maxNatural < 0}: o que sobrar de
   * {@code maxBlocks}. Devolve {diario, natural}.
   */
  public static int[] restoreSplit(ServerLevel level, Vec3 center, double radius, int maxBlocks, int maxNatural) {
    classify(level, Integer.MAX_VALUE);
    JournalLog<Entry> log = log(level);
    long now = level.getGameTime();
    log.trim(now, ArcaneConfig.RESTORE_JOURNAL_CAP.get(), window());
    double r2 = radius * radius;
    List<JournalLog.Stamped<Entry>> used = new ArrayList<>();
    for (JournalLog.Stamped<Entry> s : log.live(now, window())) {
      if (used.size() >= maxBlocks) break;
      Entry e = s.value();
      if (Vec3.atCenterOf(e.pos()).distanceToSqr(center) > r2) continue;
      if (!level.isLoaded(e.pos())) continue;
      if (level.getBlockState(e.pos()) != e.after()) continue; // alguem construiu ali: nao mexe
      used.add(s);
    }
    log.removeAll(used);
    if (!used.isEmpty()) JournalData.of(level).setDirty();
    var queue = PENDING.computeIfAbsent(level.dimension(), k -> new java.util.ArrayDeque<>());
    for (JournalLog.Stamped<Entry> s : used) queue.add(s.value());
    // Ainda sem classificar: contam como diario (teto, ritmo e preco), ate se saber que sao terreno natural.
    int journal = used.size() + restoreUnclassified(level, center, radius, maxBlocks - used.size(), queue);
    int natMax = maxNatural < 0 ? maxBlocks - journal : maxNatural;
    int nat = restoreNatural(level, center, radius, natMax, queue);
    return new int[] {journal, nat};
  }

  /** Ainda sem classificar: voltam pelo estado de antes (e o mesmo que a seed cria, quando natural). */
  private static int restoreUnclassified(ServerLevel level, Vec3 center, double radius, int max, java.util.ArrayDeque<Entry> queue) {
    var raw = JournalData.of(level).raw;
    if (raw.isEmpty() || max <= 0) return 0;
    long now = level.getGameTime();
    double r2 = radius * radius;
    int n = 0;
    for (var it = raw.long2ObjectEntrySet().fastIterator(); it.hasNext() && n < max; ) {
      var e = it.next();
      Raw r = e.getValue();
      if (now - r.tick() > window()) { it.remove(); continue; }
      BlockPos p = BlockPos.of(e.getLongKey());
      if (Vec3.atCenterOf(p).distanceToSqr(center) > r2) continue;
      if (!level.isLoaded(p)) continue;
      if (level.getBlockState(p) != r.after()) continue; // alguem construiu ali: nao mexe
      it.remove();
      queue.add(new Entry(p, r.before(), r.after(), r.author()));
      n++;
    }
    if (n > 0) JournalData.of(level).setDirty();
    return n;
  }

  /**
   * Terreno natural destruido por magia dentro da janela: volta ao que a seed cria la, sem teto de quantidade (o teto
   * da conjuracao continua valendo). So recoloca onde o lugar ainda esta vazio ou com algo que a magia deixa para tras
   * (ar, fogo, agua): se alguem construiu ali, nao mexe. Usa a mesma fila das entradas do diario.
   */
  private static int restoreNatural(ServerLevel level, Vec3 center, double radius, int max, java.util.ArrayDeque<Entry> queue) {
    if (max <= 0) return 0;
    long now = level.getGameTime();
    NaturalLog nat = natural(level);
    nat.trim(now, window());
    double r2 = radius * radius;
    int n = 0;
    List<Entry> picked = new ArrayList<>();
    var it = nat.raw().long2LongEntrySet().iterator();
    while (it.hasNext() && n < max) {
      var e = it.next();
      BlockPos p = BlockPos.of(e.getLongKey());
      if (Vec3.atCenterOf(p).distanceToSqr(center) > r2) continue;
      if (!level.isLoaded(p)) continue;
      BlockState live = level.getBlockState(p);
      if (!(live.isAir() || live.canBeReplaced())) continue; // alguem construiu ali: nao mexe (expira sozinho)
      BlockState original = NaturalTerrain.original(level, p);
      it.remove();
      if (original == null) {
        // terreno original ainda carregando: volta assim que ficar pronto (antes ficava para outra conjuracao)
        DEFERRED.computeIfAbsent(level.dimension(), k -> new it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap()).put(p.asLong(), now);
        n++;
        continue;
      }
      if (original == live) continue;
      picked.add(new Entry(p.immutable(), original, null, null));
      n++;
    }
    // De baixo para cima: cascalho e areia recolocados antes do chao embaixo caiam de novo (~1% da cratera de raio 16).
    picked.sort(java.util.Comparator.comparingInt(en -> en.pos().getY()));
    queue.addAll(picked);
    if (n > 0) JournalData.of(level).setDirty();
    return n;
  }

  /**
   * Posicoes mudadas por magia ha pouco (dentro da janela do Restaurar) perto de um ponto, sem tirar nada do diario.
   * Inclui o terreno natural destruido.
   */
  public static List<BlockPos> changedNear(ServerLevel level, Vec3 center, double radius, int max) {
    JournalLog<Entry> log = log(level);
    long now = level.getGameTime();
    List<BlockPos> out = new ArrayList<>();
    for (JournalLog.Stamped<Entry> s : log.live(now, window())) {
      if (out.size() >= max) break;
      if (Vec3.atCenterOf(s.value().pos()).distanceToSqr(center) <= radius * radius) out.add(s.value().pos());
    }
    for (var e : natural(level).raw().long2LongEntrySet()) {
      if (out.size() >= max) break;
      if (now - e.getLongValue() > window()) continue;
      BlockPos p = BlockPos.of(e.getLongKey());
      if (Vec3.atCenterOf(p).distanceToSqr(center) <= radius * radius) out.add(p);
    }
    return out;
  }

  /** Quantos blocos ainda esperam a vez de voltar nesta dimensao. */
  public static int pending(ServerLevel level) {
    var q = PENDING.get(level.dimension());
    return q == null ? 0 : q.size();
  }

  /** Poe de volta, agora, tudo o que esta na fila (testes e desligamento). */
  public static void flush(ServerLevel level) {
    while (pending(level) > 0) place(level, Integer.MAX_VALUE, Integer.MAX_VALUE);
  }

  /** Poe de volta ate {@code budget} blocos da fila (um tick de recolocacao; usado nos testes de desempenho). */
  public static void flushSome(ServerLevel level, int budget) { place(level, budget, budget); }

  /**
   * Um tick de recolocacao. Construcoes (diario) gastam {@code budget}; terreno natural (entradas sem "depois") gasta
   * {@code naturalBudget}, maior, para a cratera grande nao levar minutos (6 por tick = 17 mil blocos em 140 s).
   */
  private static void place(ServerLevel level, int budget, int naturalBudget) {
    var q = PENDING.get(level.dimension());
    if (q == null) return;
    int placed = 0;
    while (!q.isEmpty()) {
      Entry e = q.peek();
      boolean nat = e.after() == null;
      if (nat ? naturalBudget <= 0 : budget <= 0) break;
      q.poll();
      if (nat) naturalBudget--; else budget--;
      if (!level.isLoaded(e.pos())) {
        // chunk descarregado no meio do caminho: o natural volta ao log para outra conjuracao (antes se perdia)
        if (nat) natural(level).add(e.pos().asLong(), level.getGameTime());
        continue;
      }
      BlockState now = level.getBlockState(e.pos());
      // entrada natural (after nulo): so se o lugar continua vazio ou com o que a magia deixa; diario: so se igual ao de depois
      boolean ok = e.after() == null ? (now.isAir() || now.canBeReplaced()) : now == e.after();
      if (!ok) continue; // mudou no meio do caminho: nao mexe
      level.setBlock(e.pos(), e.before(), 3);
      if (placed++ % 2 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, e.pos().getX() + 0.5, e.pos().getY() + 0.6, e.pos().getZ() + 0.5, 2, 0.25, 0.25, 0.25, 0.01);
    }
    if (placed > 0 && level.getGameTime() % 3 == 0) {
      var first = q.peek();
      net.minecraft.core.BlockPos at = first != null ? first.pos() : null;
      if (at != null) level.playSound(null, at, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 0.5f, 1.2f);
    }
  }

  @SubscribeEvent
  public static void onServerTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
    if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
    for (ServerLevel lvl : event.getServer().getAllLevels()) classify(lvl, CLASSIFY_PER_TICK);
    for (var key : new ArrayList<>(DEFERRED.keySet())) {
      ServerLevel lvl = event.getServer().getLevel(key);
      if (lvl == null) DEFERRED.remove(key); else resolveDeferred(lvl);
    }
    if (PENDING.isEmpty()) return;
    int budget = ArcaneConfig.RESTORE_BLOCKS_PER_TICK.get();
    int natural = ArcaneConfig.RESTORE_NATURAL_BLOCKS_PER_TICK.get();
    for (var it = PENDING.entrySet().iterator(); it.hasNext(); ) {
      var en = it.next();
      ServerLevel lvl = event.getServer().getLevel(en.getKey());
      if (lvl == null || en.getValue().isEmpty()) { it.remove(); continue; }
      place(lvl, budget, natural);
    }
  }

  @SubscribeEvent
  public static void stopped(ServerStoppedEvent event) {
    PENDING.clear();
    DEFERRED.clear();
    NaturalTerrain.close();
  }
}
