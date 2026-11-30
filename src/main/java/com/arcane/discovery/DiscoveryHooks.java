package com.arcane.discovery;

import com.arcane.config.ArcaneConfig;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.TargetList;
import com.arcane.inscription.Inscription;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Pontos onde a descoberta de glifos acontece no jogo (QA rodada 5, item 3). A regra de quem descobre fica em
 * {@link DiscoveryService}; aqui so se decide quem sofreu ou viu cada coisa.
 */
public final class DiscoveryHooks {
  private DiscoveryHooks() {}

  /**
   * Um efeito de glifo foi aplicado: quem levou o efeito (jogador) descobre o glifo; se o glifo e de "so vendo", quem
   * esta no campo de visao do ponto do efeito tambem descobre, desde que nao seja um dos atingidos.
   */
  public static void afterEffect(ExecutionContext context, ResourceLocation glyph, TargetList effective) {
    Set<Entity> hit = Set.copyOf(effective.entities());
    // Quem conjura nao descobre pelo proprio uso: sem isso, quem usa um livro alheio aprenderia os glifos ao conjurar.
    for (Entity e : effective.entities()) {
      if (e instanceof ServerPlayer player && e != context.caster()) DiscoveryService.onEffectHit(player, glyph);
    }
    if (DiscoveryColumns.of(glyph.getPath()) != DiscoveryColumns.Column.SEEN) return;
    ServerLevel level = context.level();
    Vec3 at = effective.entities().isEmpty() ? context.position() : effective.entities().get(0).position();
    for (ServerPlayer viewer : level.getEntitiesOfClass(ServerPlayer.class, around(at), p -> p != context.caster())) {
      if (hit.contains(viewer)) continue;
      if (sees(viewer, at)) DiscoveryService.onSeen(viewer, glyph);
    }
  }

  /** Mago conjurando: quem o ve no campo de visao descobre a magia, e tambem quem ele mirou (se for jogador). */
  public static void mageCast(ServerLevel level, LivingEntity mage, Inscription spell, LivingEntity aim) {
    Vec3 at = mage.position().add(0, mage.getBbHeight() * 0.5, 0);
    for (ServerPlayer viewer : level.getEntitiesOfClass(ServerPlayer.class, around(at), p -> p != mage)) {
      if (sees(viewer, at)) DiscoveryService.onWitness(viewer, spell);
    }
    if (aim instanceof ServerPlayer target && target != mage) DiscoveryService.onWitness(target, spell);
  }

  /** Armadilha disparou sobre a criatura origem. Armadilha com tinta invisivel nao revela nada. */
  public static void trapTriggered(LivingEntity origin, Inscription inscription, ResourceLocation ink) {
    if (!(origin instanceof ServerPlayer player)) return;
    if (com.arcane.inscribing.InkRegistry.isInvisible(ink)) return;
    DiscoveryService.onTrapHit(player, inscription);
  }

  /** Quem esta a menos de DISCOVERY_RANGE do ponto. */
  private static AABB around(Vec3 at) {
    double r = ArcaneConfig.DISCOVERY_RANGE.get();
    return new AABB(at.x - r, at.y - r, at.z - r, at.x + r, at.y + r, at.z + r);
  }

  /** O jogador olha na direcao do ponto, dentro da largura de campo de visao configurada e a distancia maxima. */
  public static boolean sees(ServerPlayer viewer, Vec3 point) {
    Vec3 to = point.subtract(viewer.getEyePosition());
    double d = to.length();
    double range = ArcaneConfig.DISCOVERY_RANGE.get();
    if (d > range) return false;
    if (d < 1e-6) return true;
    double half = Math.toRadians(ArcaneConfig.DISCOVERY_VIEW_DEGREES.get() / 2.0);
    return viewer.getLookAngle().dot(to.scale(1.0 / d)) >= Math.cos(half);
  }
}
