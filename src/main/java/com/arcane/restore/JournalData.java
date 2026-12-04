package com.arcane.restore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * O diario do Restaurar de uma dimensao, salvo com o mundo ({@code data/arcane_restore_journal.dat}). Antes ficava so em
 * memoria e sumia ao fechar o servidor. Guarda no maximo o teto da config (as mais antigas saem primeiro).
 */
public final class JournalData extends SavedData {
  static final String NAME = "arcane_restore_journal";

  final JournalLog<BlockJournal.Entry> log = new JournalLog<>();
  /** Terreno natural destruido por magia (so posicoes; o original vem da seed). Sem teto de quantidade. */
  final NaturalLog natural = new NaturalLog();

  /**
   * Destruicoes feitas antes de o terreno original do chunk ficar pronto, com o estado de antes. Classificadas a cada
   * tick ({@link BlockJournal#classify}); ate la contam e sao salvas como entradas do diario.
   */
  final it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<BlockJournal.Raw> raw = new it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<>();

  /** Quantas posicoes de terreno natural estao guardadas (testes e depuracao). */
  public int naturalCount() { return natural.size(); }

  public static JournalData of(ServerLevel level) {
    return level.getDataStorage().computeIfAbsent(tag -> load(level, tag), JournalData::new, NAME);
  }

  public static JournalData load(ServerLevel level, CompoundTag tag) {
    JournalData d = new JournalData();
    var blocks = level.holderLookup(Registries.BLOCK);
    ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
    for (int i = 0; i < list.size(); i++) {
      CompoundTag e = list.getCompound(i);
      BlockJournal.Entry entry = new BlockJournal.Entry(BlockPos.of(e.getLong("p")),
          NbtUtils.readBlockState(blocks, e.getCompound("b")), NbtUtils.readBlockState(blocks, e.getCompound("a")),
          e.hasUUID("w") ? e.getUUID("w") : null);
      d.log.add(entry, e.getLong("t"), Integer.MAX_VALUE, Long.MAX_VALUE);
    }
    d.natural.load(tag.getLongArray("natural"));
    return d;
  }

  @Override
  public CompoundTag save(CompoundTag tag) {
    ListTag list = new ListTag();
    for (var s : log.oldestFirst()) {
      CompoundTag e = new CompoundTag();
      e.putLong("p", s.value().pos().asLong());
      e.put("b", NbtUtils.writeBlockState(s.value().before()));
      e.put("a", NbtUtils.writeBlockState(s.value().after()));
      e.putLong("t", s.tick());
      if (s.value().author() != null) e.putUUID("w", s.value().author());
      list.add(e);
    }
    // sem classificar: salvas como entradas do diario (ao carregar, entram no diario como estao)
    int room = com.arcane.config.ArcaneConfig.RESTORE_JOURNAL_CAP.get() - list.size();
    for (var en : raw.long2ObjectEntrySet()) {
      if (room-- <= 0) break; // o teto do diario vale tambem para o que e salvo
      BlockJournal.Raw r = en.getValue();
      CompoundTag e = new CompoundTag();
      e.putLong("p", en.getLongKey());
      e.put("b", NbtUtils.writeBlockState(r.before()));
      e.put("a", NbtUtils.writeBlockState(r.after()));
      e.putLong("t", r.tick());
      if (r.author() != null) e.putUUID("w", r.author());
      list.add(e);
    }
    tag.put("entries", list);
    tag.putLongArray("natural", natural.toArray());
    return tag;
  }
}
