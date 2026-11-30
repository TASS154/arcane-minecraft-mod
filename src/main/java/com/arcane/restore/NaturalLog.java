package com.arcane.restore;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/**
 * Posicoes de terreno natural destruidas por magia, com o tick da ultima destruicao. Nao guarda o estado: o que
 * voltar e o que a seed cria la ({@link NaturalTerrain}). Sem teto de quantidade (e isso que deixa crateras grandes
 * voltarem inteiras); a validade continua sendo a janela do Restaurar. Salvo com o mundo em {@link JournalData}.
 */
public final class NaturalLog {
  /** Posicao (BlockPos.asLong) -> tick. Posicao repetida so atualiza o tick. */
  private final Long2LongOpenHashMap ticks = new Long2LongOpenHashMap();

  NaturalLog() {
    ticks.defaultReturnValue(Long.MIN_VALUE);
  }

  void add(long pos, long tick) {
    ticks.put(pos, tick);
  }

  int size() { return ticks.size(); }

  /** Acesso direto para varredura com remocao (o Restaurar tira o que voltou). */
  Long2LongOpenHashMap raw() { return ticks; }

  void clear() { ticks.clear(); }

  /** Tira o que passou da janela. */
  void trim(long now, long window) {
    ticks.long2LongEntrySet().removeIf(e -> now - e.getLongValue() > window);
  }

  /** Lista plana (posicao, tick, posicao, tick...) para gravar no NBT. */
  long[] toArray() {
    long[] out = new long[ticks.size() * 2];
    int i = 0;
    for (var e : ticks.long2LongEntrySet()) {
      out[i++] = e.getLongKey();
      out[i++] = e.getLongValue();
    }
    return out;
  }

  void load(long[] flat) {
    for (int i = 0; i + 1 < flat.length; i += 2) ticks.put(flat[i], flat[i + 1]);
  }
}
