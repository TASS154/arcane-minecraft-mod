package com.arcane.execution.handlers;

import com.arcane.api.effect.EffectHandler;
import com.arcane.execution.EffectCall;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import com.arcane.pocket.ArcanePocket;
import net.minecraft.server.level.ServerPlayer;

/** Efeitos da Fase 5: Bolso Arcano e Restaurar. */
public final class Phase5Effects {
  private Phase5Effects() {}

  /**
   * Restaurar: recompoe os blocos que magias destruiram ha pouco, no raio (padrao 10, ate 16) em volta do alvo ou de voce.
   * Os blocos voltam aos poucos (RESTORE_BLOCKS_PER_TICK por tick), do mais novo para o mais antigo. Cobra mana por bloco escolhido; sem mana para todos, volta so o que ela paga. Sem recarga.
   */
  public static class Restore implements EffectHandler {
    @Override
    public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
      var caster = context.caster();
      if (!com.arcane.config.ArcaneConfig.RESTORE_ENABLED.get()) {
        say(caster, "message.arcane.restore.disabled");
        return;
      }
      net.minecraft.world.phys.Vec3 center = caster.position();
      for (var e : targets.entities()) if (e != caster) { center = e.position(); break; }
      if (center == caster.position()) {
        if (!targets.points().isEmpty()) center = targets.points().get(0);
        else if (!targets.blocks().isEmpty()) center = net.minecraft.world.phys.Vec3.atCenterOf(targets.blocks().get(0).pos());
      }
      double radius = Math.max(2.0, Math.min(16.0, context.amplify(call.parameters().getOrDefault("radius", 10.0), call.magnitudeKeys(), "radius")));
      int cap = com.arcane.config.ArcaneConfig.RESTORE_MAX_BLOCKS.get();
      int natCap = com.arcane.config.ArcaneConfig.RESTORE_NATURAL_MAX_BLOCKS.get();
      double perBlock = com.arcane.config.ArcaneConfig.RESTORE_MANA_PER_BLOCK.get();
      double perNatural = com.arcane.config.ArcaneConfig.RESTORE_MANA_PER_NATURAL_BLOCK.get();
      com.arcane.execution.ManaState mana = caster instanceof net.minecraft.world.entity.player.Player pl ? com.arcane.grimoire.GrimoireAttachments.getManaOrCreate(pl) : null;
      if (mana != null && perBlock > 0) cap = Math.min(cap, (int) Math.floor(mana.current() / perBlock));
      // Terreno natural (teste de 30 nov): teto e preco proprios, para uma cratera grande voltar numa conjuracao.
      // A mana paga as construcoes primeiro; o que sobra paga o terreno.
      int[] split = com.arcane.restore.BlockJournal.restoreSplit(context.level(), center, radius, Math.max(0, cap),
          mana != null && perNatural > 0 ? 0 : natCap);
      double spent = split[0] * perBlock;
      if (mana != null && perNatural > 0) {
        int afford = (int) Math.floor(Math.max(0.0, mana.current() - spent) / perNatural);
        int more = Math.min(natCap, afford);
        if (more > 0) split[1] += com.arcane.restore.BlockJournal.restoreSplit(context.level(), center, radius, 0, more)[1];
        spent += split[1] * perNatural;
      }
      int done = split[0] + split[1];
      if (mana != null && spent > 0) mana.set((float) Math.max(0.0, mana.current() - spent));
      if (done > 0) {
        context.level().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, center.x, center.y + 1.0, center.z, 24, radius * 0.35, 0.8, radius * 0.35, 0.02);
      }
      say(caster, done > 0 ? "message.arcane.restore.done" : "message.arcane.restore.nothing", done);
    }

    private static void say(net.minecraft.world.entity.LivingEntity who, String key, Object... args) {
      if (who instanceof net.minecraft.world.entity.player.Player p) p.displayClientMessage(net.minecraft.network.chat.Component.translatable(key, args), true);
    }
  }

  /** Bolso Arcano: abre o armazenamento pessoal de quem conjura (so jogadores; magos NPC nao tem bolso). */
  public static class Pocket implements EffectHandler {
    @Override
    public void apply(ExecutionContext context, EffectCall call, TargetList targets) {
      if (context.caster() instanceof ServerPlayer player) ArcanePocket.open(player);
    }
  }
}
