package com.arcane.client.render;

import com.arcane.ArcaneMod;
import com.arcane.execution.SpellElement;
import com.arcane.fx.Fx;
import com.arcane.fx.FxFamilies;
import com.arcane.fx.FxSettings;
import com.arcane.network.packet.S2CRainCloudPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Nuvem da forma Chuva, toda desenhada no cliente a partir de {@link S2CRainCloudPacket} (inicio e fim; nenhum custo de
 * rede por gota). Tres fases ({@link RainCloudShape.Phase}):
 * <ol>
 *   <li><b>Forma:</b> em cerca de 1 s os puffs de nevoa (particulas da familia {@code mist}, pela fachada {@link Fx})
 *       nascem do centro para a borda na altura da nuvem e o disco escuro da base cresce.</li>
 *   <li><b>Sustenta:</b> os puffs renascem e riscos de chuva (quads geometricos, aditivos, claros no pe e transparentes
 *       no alto) caem sem parar dentro do raio, a cada tick, ate o chao ou o teto de cada coluna. Respingos leves
 *       (particula do elemento) onde o risco toca o chao.</li>
 *   <li><b>Dissolve:</b> a chuva enfraquece, o disco some e os puffs deixam de renascer.</li>
 * </ol>
 * O orcamento vem de {@link FxSettings} (qualidade e teto por fonte), traduzido por {@link RainCloudShape}. NAO visto em jogo.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID, value = Dist.CLIENT)
public final class RainCloudRenderer {
  /** Nuvens vivas ao mesmo tempo (a mais antiga sai). */
  public static final int MAX_CLOUDS = 4;
  /** Longe disso do jogador a nuvem nao gera puffs nem riscos (o relogio dela continua). */
  public static final double ACTIVE_RANGE = 96.0;
  /** Alfa do risco de chuva no pe e do alto (0, o risco se apaga para cima). */
  public static final float STREAK_ALPHA = 0.5f;
  /** Escurecimento do disco da base em relacao ao cinza da nuvem. */
  public static final float DISC_DARKEN = 0.6f;
  /** Quanto abaixo da altura da nuvem fica o disco da base, e quanto abaixo do chao mirado a busca de chao desce, em blocos. */
  public static final double DISC_DROP = 0.4;
  public static final int FLOOR_SCAN_BELOW = 2;
  /** Escala do respingo no chao (particula do elemento) e sua velocidade para cima. */
  public static final float SPLASH_SCALE = 0.5f;
  public static final double SPLASH_LIFT = 0.05;

  private static final Map<Integer, Cloud> CLOUDS = new LinkedHashMap<>();
  private static ClientLevel lastLevel;

  private RainCloudRenderer() {}

  /** Um risco de chuva: x e z absolutos, {@code y} e a ponta de baixo (cabeca) neste tick; cai {@code speed} por tick. */
  private static final class Streak {
    final double x, z, floor, speed, length;
    double y;

    Streak(double x, double y, double z, double floor, double speed, double length) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.floor = floor;
      this.speed = speed;
      this.length = length;
    }
  }

  private static final class Cloud {
    final int id;
    final Vec3 center;
    final double cloudY;
    final float radius;
    int duration;
    final int rgb;
    final SpellElement element;
    final long seed;
    final List<RainCloudShape.Puff> puffs;
    final List<Streak> streaks = new ArrayList<>();
    final Random random;
    int age;

    Cloud(S2CRainCloudPacket p, long seed, double quality) {
      this.id = p.id();
      this.center = p.center();
      this.cloudY = p.center().y + p.cloudHeight();
      this.radius = Math.max(1f, p.radius());
      this.duration = p.ticks();
      this.rgb = p.rgb();
      this.element = SpellElement.byOrdinal(p.element());
      this.seed = seed;
      this.puffs = RainCloudShape.puffs(seed, radius, RainCloudShape.puffCount(radius, quality));
      this.random = new Random(seed ^ 0x5DEECE66DL);
    }
  }

  // ------------------------------------------------------------------ pacote
  public static void start(S2CRainCloudPacket p) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) return;
    CLOUDS.remove(p.id()); // a mesma conjuracao de novo reinicia a nuvem
    CLOUDS.put(p.id(), new Cloud(p, p.id() * 31L + mc.level.getGameTime(), FxSettings.quality()));
    while (CLOUDS.size() > MAX_CLOUDS) {
      Iterator<Integer> oldest = CLOUDS.keySet().iterator();
      oldest.next();
      oldest.remove();
    }
  }

  /** A zona acabou: a nuvem entra na dissolucao agora (se ja nao estiver mais perto do fim). */
  public static void end(int id) {
    Cloud c = CLOUDS.get(id);
    if (c != null) c.duration = Math.min(c.duration, c.age + RainCloudShape.DISSOLVE_TICKS);
  }

  /** Quantas nuvens estao vivas (diagnostico). */
  public static int active() { return CLOUDS.size(); }

  // ------------------------------------------------------------------ tick: puffs, riscos, respingos
  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END) return;
    Minecraft mc = Minecraft.getInstance();
    ClientLevel level = mc.level;
    if (level != lastLevel) {
      CLOUDS.clear();
      lastLevel = level;
    }
    if (level == null || mc.player == null || CLOUDS.isEmpty() || mc.isPaused()) return;
    double quality = FxSettings.quality();
    int maxPerCast = FxSettings.maxPerCast();
    Iterator<Cloud> it = CLOUDS.values().iterator();
    while (it.hasNext()) {
      Cloud c = it.next();
      c.age++;
      if (c.age >= c.duration) {
        it.remove();
        continue;
      }
      if (mc.player.position().distanceToSqr(c.center) > ACTIVE_RANGE * ACTIVE_RANGE) {
        c.streaks.clear();
        continue;
      }
      fall(level, c);
      spawnPuffs(level, c);
      spawnStreaks(level, c, quality, maxPerCast);
    }
  }

  /** Puffs de nevoa na altura da nuvem: nascem do centro para a borda e renascem ate perto do fim. */
  private static void spawnPuffs(ClientLevel level, Cloud c) {
    int tint = RainCloudShape.cloudTint(c.rgb);
    float scale = RainCloudShape.puffScale(c.radius);
    var options = Fx.options(FxFamilies.MIST, c.element, Fx.Role.REACTION, scale, tint);
    for (RainCloudShape.Puff p : c.puffs) {
      if (!RainCloudShape.puffSpawns(p, c.age, c.duration)) continue;
      level.addParticle(options, c.center.x + p.dx(), c.cloudY + p.dy(), c.center.z + p.dz(),
          (c.random.nextDouble() - 0.5) * 0.01, 0.0, (c.random.nextDouble() - 0.5) * 0.01);
    }
  }

  /** Riscos novos neste tick, ja com o chao (ou teto) da coluna resolvido; o orcamento vem da qualidade e do teto de FxSettings. */
  private static void spawnStreaks(ClientLevel level, Cloud c, double quality, int maxPerCast) {
    float intensity = RainCloudShape.rainIntensity(c.age, c.duration);
    int n = Math.round(RainCloudShape.dropsPerTick(c.radius, quality, maxPerCast) * intensity);
    if (n <= 0) return;
    var drops = RainCloudShape.drops(c.seed, c.age, c.radius, n);
    for (int i = 0; i < drops.size(); i++) {
      var d = drops.get(i);
      double x = c.center.x + d.dx(), z = c.center.z + d.dz();
      double floor = floorAt(level, c, x, z);
      double top = c.cloudY - 0.2 - d.speed() * (i + 0.5) / drops.size(); // espalha o nascimento dentro do tick
      if (floor >= top) continue;
      c.streaks.add(new Streak(x, top, z, floor, d.speed(), d.length()));
    }
  }

  /** Faz cada risco cair um passo; o que chega ao chao some e, de vez em quando, vira um respingo leve. */
  private static void fall(ClientLevel level, Cloud c) {
    int tint = RainCloudShape.streakTint(c.rgb);
    var options = Fx.options(c.element, Fx.Role.TRAIL, SPLASH_SCALE, tint);
    Iterator<Streak> it = c.streaks.iterator();
    while (it.hasNext()) {
      Streak s = it.next();
      s.y -= s.speed;
      if (s.y > s.floor) continue;
      it.remove();
      if (c.random.nextDouble() < RainCloudShape.SPLASH_CHANCE) {
        level.addParticle(options, s.x, s.floor + 0.05, s.z, (c.random.nextDouble() - 0.5) * 0.04, SPLASH_LIFT + c.random.nextDouble() * 0.04,
            (c.random.nextDouble() - 0.5) * 0.04);
      }
    }
  }

  /** Altura onde a gota da coluna (x, z) para: do alto da nuvem para baixo, o primeiro bloco solido ou liquido; sem nenhum, o chao mirado. */
  private static double floorAt(ClientLevel level, Cloud c, double x, double z) {
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
    int bottom = (int) Math.floor(c.center.y) - FLOOR_SCAN_BELOW;
    for (int y = (int) Math.floor(c.cloudY); y >= bottom; y--) {
      pos.set(bx, y, bz);
      BlockState state = level.getBlockState(pos);
      if (!state.getCollisionShape(level, pos).isEmpty()) {
        return y + Math.min(1.0, state.getCollisionShape(level, pos).max(Direction.Axis.Y));
      }
      if (!state.getFluidState().isEmpty()) return y + state.getFluidState().getHeight(level, pos);
    }
    return c.center.y;
  }

  // ------------------------------------------------------------------ render: disco da base e riscos
  @SubscribeEvent
  public static void render(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CLOUDS.isEmpty()) return;
    Minecraft mc = Minecraft.getInstance();
    PoseStack pose = event.getPoseStack();
    Vec3 cam = event.getCamera().getPosition();
    float partial = event.getPartialTick();
    MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
    double quality = FxSettings.quality();
    pose.pushPose();
    pose.translate(-cam.x, -cam.y, -cam.z);
    Matrix4f m = pose.last().pose();
    VertexConsumer disc = buffers.getBuffer(RenderType.debugQuads());
    for (Cloud c : CLOUDS.values()) {
      if (cam.distanceToSqr(c.center) <= ACTIVE_RANGE * ACTIVE_RANGE) drawDisc(disc, m, c, partial, quality);
    }
    buffers.endBatch(RenderType.debugQuads());
    VertexConsumer lines = buffers.getBuffer(RenderType.lightning());
    for (Cloud c : CLOUDS.values()) {
      if (!c.streaks.isEmpty() && cam.distanceToSqr(c.center) <= ACTIVE_RANGE * ACTIVE_RANGE) drawStreaks(lines, m, c, cam, partial);
    }
    pose.popPose();
    buffers.endBatch(RenderType.lightning());
  }

  /** Disco escuro e macio na base da nuvem (centro opaco, borda transparente); cresce na formacao e some na dissolucao. */
  private static void drawDisc(VertexConsumer out, Matrix4f m, Cloud c, float partial, double quality) {
    float s = RainCloudShape.strength(c.age + partial, c.duration);
    if (s <= 0.01f) return;
    int tint = RainCloudShape.mixRgb(RainCloudShape.cloudTint(c.rgb), 0x000000, 1f - DISC_DARKEN);
    float r = ((tint >> 16) & 255) / 255f, g = ((tint >> 8) & 255) / 255f, b = (tint & 255) / 255f;
    float a = RainCloudShape.DISC_ALPHA * s;
    double radius = c.radius * (0.6 + 0.4 * s);
    float y = (float) (c.cloudY - DISC_DROP);
    float cx = (float) c.center.x, cz = (float) c.center.z;
    int n = RainCloudShape.discSegments(quality);
    for (int i = 0; i < n; i++) {
      double a0 = Math.PI * 2.0 * i / n, a1 = Math.PI * 2.0 * (i + 1) / n;
      float x0 = cx + (float) (Math.cos(a0) * radius), z0 = cz + (float) (Math.sin(a0) * radius);
      float x1 = cx + (float) (Math.cos(a1) * radius), z1 = cz + (float) (Math.sin(a1) * radius);
      // os dois sentidos: o disco se ve por baixo e por cima, com ou sem descarte de faces
      out.vertex(m, cx, y, cz).color(r, g, b, a).endVertex();
      out.vertex(m, x0, y, z0).color(r, g, b, 0f).endVertex();
      out.vertex(m, x1, y, z1).color(r, g, b, 0f).endVertex();
      out.vertex(m, cx, y, cz).color(r, g, b, a).endVertex();
      out.vertex(m, cx, y, cz).color(r, g, b, a).endVertex();
      out.vertex(m, x1, y, z1).color(r, g, b, 0f).endVertex();
      out.vertex(m, x0, y, z0).color(r, g, b, 0f).endVertex();
      out.vertex(m, cx, y, cz).color(r, g, b, a).endVertex();
    }
  }

  /** Riscos de chuva: quads verticais virados para a camera (so no eixo Y), claros no pe e transparentes no alto. */
  private static void drawStreaks(VertexConsumer out, Matrix4f m, Cloud c, Vec3 cam, float partial) {
    int tint = RainCloudShape.streakTint(c.rgb);
    float r = ((tint >> 16) & 255) / 255f, g = ((tint >> 8) & 255) / 255f, b = (tint & 255) / 255f;
    float alpha = STREAK_ALPHA * RainCloudShape.strength(c.age + partial, c.duration);
    if (alpha <= 0.01f) return;
    double half = RainCloudShape.DROP_WIDTH * 0.5;
    for (Streak s : c.streaks) {
      double bottom = Math.max(s.floor, s.y - s.speed * partial);
      double top = Math.min(c.cloudY, bottom + s.length);
      if (top <= bottom) continue;
      double dx = cam.x - s.x, dz = cam.z - s.z;
      double len = Math.sqrt(dx * dx + dz * dz);
      if (len < 1e-4) continue;
      float px = (float) (-dz / len * half), pz = (float) (dx / len * half);
      float x = (float) s.x, z = (float) s.z, yb = (float) bottom, yt = (float) top;
      out.vertex(m, x - px, yb, z - pz).color(r, g, b, alpha).endVertex();
      out.vertex(m, x + px, yb, z + pz).color(r, g, b, alpha).endVertex();
      out.vertex(m, x + px, yt, z + pz).color(r, g, b, 0f).endVertex();
      out.vertex(m, x - px, yt, z - pz).color(r, g, b, 0f).endVertex();
      out.vertex(m, x - px, yt, z - pz).color(r, g, b, 0f).endVertex();
      out.vertex(m, x + px, yt, z + pz).color(r, g, b, 0f).endVertex();
      out.vertex(m, x + px, yb, z + pz).color(r, g, b, alpha).endVertex();
      out.vertex(m, x - px, yb, z - pz).color(r, g, b, alpha).endVertex();
    }
  }
}
