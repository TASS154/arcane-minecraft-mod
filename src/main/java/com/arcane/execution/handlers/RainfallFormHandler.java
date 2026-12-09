package com.arcane.execution.handlers;

import com.arcane.api.form.FormHandler;
import com.arcane.config.ArcaneConfig;
import com.arcane.execution.DeliveryResult;
import com.arcane.execution.DeliverySpec;
import com.arcane.execution.ExecutionContext;
import com.arcane.execution.Region;
import com.arcane.execution.ShapeGeometry;
import com.arcane.execution.SpellElement;
import com.arcane.execution.Targeting;
import com.arcane.execution.TargetList;
import com.arcane.execution.Wetness;
import com.arcane.execution.Zones;
import com.arcane.inscription.CompiledExecutionPlan;
import com.arcane.network.ModNetwork;
import com.arcane.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Chuva ("eu faco o ceu cair aqui"). Uma nuvem se forma sobre o ponto mirado (assentado no chao) e chove em volta dele.
 * A forma e uma zona propria (Zones): cada pulso, a cada segundo, chama {@link #deliver} de novo; os efeitos que vierem
 * depois (Fogo, Congelar, Veneno...) agem sobre o que este metodo entrega.
 * <ul>
 *   <li>Criaturas: so as que estao SEM TETO. O teto e testado por criatura: do topo do corpo (centro do topo) ate a
 *       nuvem nao pode haver bloco que bloqueie movimento. Quem conjura entra na lista (use Exceto Eu para se poupar).</li>
 *   <li>Dentro de casa: a nuvem desce ate 1 bloco abaixo do teto mais baixo acima do centro (nao falha).</li>
 *   <li>Blocos: o chao exposto sem teto dentro do circulo. Com Fogo, a gota nao molha nem apaga; sem Fogo, apaga fogo e
 *       rega plantacoes (terra) em ate {@code rainfallBlocksPerPulse} blocos por pulso, se o mundo puder ser alterado.</li>
 *   <li>Pontos: ate {@code rainfallDropsPerPulse} gotas que caem no chao, sorteadas no circulo sem teto (Chuva + Fogo
 *       acende o chao nesses pontos).</li>
 *   <li>Molhado: criatura sem teto fica molhada (Wetness), exceto com Fogo na magia.</li>
 *   <li>Sem chao debaixo do ponto mirado: falha antes de cobrar mana (ver CastingService).</li>
 * </ul>
 * Numeros provisorios em ArcaneConfig (rainfall*) e no glifo (raio, segundos e intervalo fixo de 1 s).
 */
public class RainfallFormHandler implements FormHandler {
  public static final double DEFAULT_RADIUS = 5.0;
  /** Numero de celulas de ar em volta do centro do ceu que a busca de teto considera (limite de seguranca). */
  private static final int MAX_CLOUD_CELLS = 24;
  /** Duracao (ticks) da nuvem no cliente quando a magia nao vira zona (so uma entrega): 2 s. */
  static final int LONE_CLOUD_TICKS = 40;

  /** Raio real do circulo: o da magia (com Area) ou o do circulo ritual. */
  public static double radiusFor(ExecutionContext context, DeliverySpec spec) {
    if (context.ritualCenter() != null && context.ritualRadius() > 0.0) return context.ritualRadius();
    return Math.max(1.0, Math.min(ExecutionContext.cap(24.0),
        context.coverRadius(spec.parameters().getOrDefault("radius", DEFAULT_RADIUS) * context.areaFactor())));
  }

  @Override
  public DeliveryResult deliver(ExecutionContext context, DeliverySpec spec) {
    ServerLevel level = context.level();
    boolean ritual = context.ritualCenter() != null && context.ritualRadius() > 0.0;
    double radius = radiusFor(context, spec);
    if (!ritual && !Region.mayManifest(context, spec, radius)) return DeliveryResult.stop(TargetList.empty());
    Vec3 ground = ritual ? context.ritualCenter()
        : Region.of(context, spec, ShapeGeometry.COLUMN, radius).center();

    BlockPos at = BlockPos.containing(ground);
    int g = at.getY();
    double cloudHeight = ritual ? ArcaneConfig.RAINFALL_RITUAL_CLOUD_HEIGHT.get() : ArcaneConfig.RAINFALL_CLOUD_HEIGHT.get();
    int cloud = cloudCell(level, at.getX(), g, Math.min(MAX_CLOUD_CELLS, (int) Math.round(cloudHeight)), at.getZ());
    // Cilindro do circulo: do chao (um pouco abaixo) ate a celula da nuvem. A Region ja cuida de quem esta dentro.
    Region sky = new Region(ShapeGeometry.COLUMN, new Vec3(ground.x, g, ground.z), radius, cloud - g + 1.0, context.look());
    boolean fire = hasFire(context.plan());

    // Criaturas sem teto (o conjurador tambem, se estiver la; Exceto Eu filtra depois)
    List<Entity> wet = new ArrayList<>();
    for (Entity e : sky.entities(level, context.caster(), true)) {
      int fromY = Mth.ceil(e.getBoundingBox().maxY);
      if (!roofed(level, Mth.floor(e.getX()), fromY, cloud, Mth.floor(e.getZ()))) wet.add(e);
    }
    if (!fire) {
      for (Entity e : wet) Wetness.soak(level, e, ArcaneConfig.RAINFALL_WET_TICKS.get());
    }

    // Blocos expostos sem teto (a superficie molhada) e, sem Fogo, o que a chuva apaga ou rega
    List<TargetList.BlockTarget> blocks = new ArrayList<>();
    for (var b : sky.exposedBlocks(level, 1500)) {
      BlockPos p = b.pos();
      if (roofed(level, p.getX(), p.getY() + 1, cloud, p.getZ())) continue;
      blocks.add(b);
    }
    if (!fire) quenchAndWater(context, blocks);

    // Gotas no chao: ate N pontos sorteados no circulo, cada um no chao sem teto
    List<Vec3> drops = new ArrayList<>();
    int want = ArcaneConfig.RAINFALL_DROPS_PER_PULSE.get();
    for (int i = 0; i < want; i++) {
      double angle = level.random.nextDouble() * Math.PI * 2.0;
      double dist = radius * Math.sqrt(level.random.nextDouble());
      int x = Mth.floor(ground.x + Math.cos(angle) * dist);
      int z = Mth.floor(ground.z + Math.sin(angle) * dist);
      Vec3 drop = surfaceUnder(level, x, g, cloud, z);
      if (drop != null) drops.add(drop);
    }

    presence(context, ground, cloud, radius);
    return DeliveryResult.of(new TargetList(wet, blocks, drops));
  }

  /** Sem Fogo na magia: apaga fogo e rega a terra sem teto, ate o limite por pulso e se o mundo puder ser alterado. */
  private static void quenchAndWater(ExecutionContext context, List<TargetList.BlockTarget> blocks) {
    ServerLevel level = context.level();
    int budget = ArcaneConfig.RAINFALL_BLOCKS_PER_PULSE.get();
    for (var b : blocks) {
      if (budget <= 0) break;
      BlockPos pos = b.pos();
      BlockState state = level.getBlockState(pos);
      boolean fireBlock = state.getBlock() instanceof BaseFireBlock;
      boolean dryFarm = state.hasProperty(FarmBlock.MOISTURE) && state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE;
      if (!fireBlock && !dryFarm) continue;
      if (!Targeting.mayAlterWorld(context, pos)) continue;
      if (fireBlock) level.removeBlock(pos, false);
      else level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
      budget--;
    }
  }

  /**
   * Presenca: o som de goteira a cada pulso e, so na conjuracao (nao nos pulsos da zona), o inicio da nuvem no cliente
   * ({@link S2CRainCloudPacket}): a nuvem, os puffs e as gotas sao desenhados la, sem anel nem particulas por pulso.
   * O fim vai de {@code Zones.finish} ({@link #sendCloudEnd}). Quem chega depois do inicio nao ve a nuvem (aceito).
   */
  private static void presence(ExecutionContext context, Vec3 ground, int cloud, double radius) {
    ServerLevel level = context.level();
    Vec3 cloudAt = new Vec3(ground.x, cloud + 0.5, ground.z);
    String trigger = context.trigger().type();
    if (!"zone_tick".equals(trigger) && !"zone_end".equals(trigger)) {
      SpellElement element = rainElement(context.plan());
      ModNetwork.sendRainCloudStart(level, cloudId(context.caster().getUUID(), context.position()), ground,
          (float) (cloudAt.y - ground.y), (float) radius, cloudTicks(context.plan()), element.color(), element.ordinal());
    }
    level.playSound(null, cloudAt.x, cloudAt.y, cloudAt.z, ModSounds.RAINFALL_DROP.get(), SoundSource.PLAYERS, 0.6f, 1.0f);
  }

  /** Duracao da nuvem no cliente: a da zona (a mesma conta de {@code Zones.begin}); sem zona, {@link #LONE_CLOUD_TICKS}. */
  static int cloudTicks(CompiledExecutionPlan plan) {
    double seconds = plan.delivery().parameters().getOrDefault("zone_seconds", 0.0);
    if (seconds <= 0.0) return LONE_CLOUD_TICKS;
    return (int) Math.round(Math.min(Zones.MAX_SECONDS, seconds) * 20);
  }

  /**
   * Id da nuvem: o mesmo na conjuracao e no fim da zona. Sai do conjurador e da posicao congelada da zona (a que o
   * {@code Zones.Zone} guarda), arredondada a 1/16 de bloco.
   */
  public static int cloudId(UUID caster, Vec3 position) {
    return Objects.hash(caster, Math.round(position.x * 16.0), Math.round(position.y * 16.0), Math.round(position.z * 16.0));
  }

  /** Fim da nuvem, chamado quando a zona de uma Chuva acaba (o cliente dissolve a nuvem). Ignora zonas de outras formas. */
  public static void sendCloudEnd(ServerLevel level, CompiledExecutionPlan plan, UUID caster, Vec3 zonePosition) {
    if (!plan.delivery().formId().getPath().equals("rainfall")) return;
    ModNetwork.sendRainCloudEnd(level, cloudId(caster, zonePosition));
  }

  /** Elemento da chuva: o do primeiro efeito; sem elemento proprio, a chuva e gelada (azul). */
  static SpellElement rainElement(CompiledExecutionPlan plan) {
    SpellElement e = SpellElement.of(plan);
    return e == SpellElement.ARCANE ? SpellElement.FROST : e;
  }

  /** Alguma parte da magia e Fogo? (Com Fogo a gota nao molha: viraria vapor e o Fogo nunca pegaria.) */
  static boolean hasFire(CompiledExecutionPlan plan) {
    for (var segment : plan.segments()) {
      for (var effect : segment.effects()) {
        if (SpellElement.ofGlyph(effect.glyphId().getPath()) == SpellElement.FIRE) return true;
      }
    }
    return false;
  }

  /** Celula de ar da nuvem: 1 bloco abaixo do teto mais baixo acima do centro, se houver um dentro da altura; senao o topo. */
  static int cloudCell(Level level, int x, int groundCell, int cells, int z) {
    for (int y = groundCell + 1; y <= groundCell + cells; y++) {
      if (solid(level, x, y, z)) return Math.max(groundCell, y - 1);
    }
    return groundCell + cells;
  }

  /** Ha algum bloco que bloqueie movimento na coluna (x, z) entre as celulas fromY e toY (inclusive)? */
  static boolean roofed(Level level, int x, int fromY, int toY, int z) {
    for (int y = fromY; y <= toY; y++) {
      if (solid(level, x, y, z)) return true;
    }
    return false;
  }

  static boolean solid(Level level, int x, int y, int z) {
    BlockPos p = new BlockPos(x, y, z);
    return !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
  }

  /** Ponto de gota no chao da coluna (x, z), se o chao estiver sem teto; senao null. */
  static Vec3 surfaceUnder(Level level, int x, int groundCell, int cloud, int z) {
    for (int y = cloud; y >= groundCell - 2; y--) {
      if (!solid(level, x, y, z)) continue;
      if (roofed(level, x, y + 1, cloud, z)) return null;
      return new Vec3(x + 0.5, y + 1.0, z + 0.5);
    }
    return null;
  }
}
