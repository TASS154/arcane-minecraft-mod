package com.arcane.client.render;

import com.arcane.ArcaneMod;
import com.arcane.client.ClientPrefs;
import com.arcane.fx.FxSettings;
import com.arcane.network.packet.S2CEdgePulsePacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Pulso de bordas do glifo Eco, a parte geometrica (o contorno do que se ve, por post, fica em {@code client/post/ArcanePost}). Tudo vem de
 * {@link S2CEdgePulsePacket}, so para quem conjurou. Tres fases:
 * <ol>
 *   <li><b>Cresce:</b> em cerca de 1,2 s o anel (faixa de torus com um nucleo mais fino e claro) vai de 0 ao raio final, com um
 *       disco fino aditivo atras dele que decai para dentro. Sai do jogo base so a geometria; nenhuma particula.</li>
 *   <li><b>Revela:</b> cada aresta das faces de parede que o servidor mandou acende quando a frente do anel passa por ela e
 *       e desenhada SEM teste de profundidade ({@link ArcaneRenderTypes#GLOW_NO_DEPTH}), entao o contorno aparece atras da
 *       parede. Os cantos ficam mais claros que o meio da aresta.</li>
 *   <li><b>Apaga:</b> o anel some em cerca de 1,5 s e as arestas apagam aos poucos ({@link PulseMath#EDGE_LINGER_TICKS}).</li>
 * </ol>
 * Orcamento por quadro: {@link PulseMath#EDGE_BUDGET} arestas (as mais recentes), reduzido pela qualidade de {@link FxSettings}.
 * A opcao {@code edgePulse} do cliente desliga tudo e "reduzir clarões" corta a intensidade pela metade. NAO visto em jogo.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID, value = Dist.CLIENT)
public final class EdgePulseRenderer {
  /** Pulsos vivos ao mesmo tempo (o mais antigo sai). */
  public static final int MAX_PULSES = 3;
  /** Alfa do nucleo do anel, do corpo macio do torus e do disco fino atras dele. */
  public static final float CORE_ALPHA = 0.9f, BODY_ALPHA = 0.35f, DISC_ALPHA = 0.16f;
  /** O nucleo do anel e este tanto da meia largura da faixa; e quanto ele e clareado (fracao de branco). */
  public static final float CORE_THICKNESS = 0.3f, CORE_WHITE = 0.5f;
  /** Linhas do disco, atras do anel, ate este numero de comprimentos de rastro. */
  public static final int DISC_ROWS = 6;
  public static final float DISC_TRAILS = 3f;
  /** Alfa da aresta no canto (1 x brilho) e no meio (esta fracao), e a fracao de branco no canto. */
  public static final float EDGE_ALPHA = 0.85f, EDGE_MID_FRACTION = 0.4f, EDGE_CORNER_WHITE = 0.55f;
  /** Largura da aresta (blocos): piso, mais um tanto por bloco de distancia da camera (para continuar legivel longe), com teto. */
  public static final float EDGE_WIDTH_MIN = 0.03f, EDGE_WIDTH_PER_BLOCK = 0.004f, EDGE_WIDTH_MAX = 0.14f;

  private static final List<Pulse> PULSES = new ArrayList<>();
  private static ClientLevel lastLevel;

  private EdgePulseRenderer() {}

  private static final class Pulse {
    final Vec3 origin;
    final float radius;
    final int rgb, rgb2;
    final int baseX, baseY, baseZ;
    final EdgeSweep.EdgeSet edges;
    int age;

    Pulse(S2CEdgePulsePacket p) {
      this.origin = p.origin();
      this.radius = p.radius();
      this.rgb = p.rgb();
      this.rgb2 = p.rgb2();
      this.baseX = p.base().getX();
      this.baseY = p.base().getY();
      this.baseZ = p.base().getZ();
      this.edges = EdgeSweep.build(p.points(), p.count(), origin.x - baseX, origin.y - baseY, origin.z - baseZ, radius);
    }
  }

  // ------------------------------------------------------------------ pacote
  public static void start(S2CEdgePulsePacket p) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null || !ClientPrefs.edgePulse()) return;
    PULSES.add(new Pulse(p));
    while (PULSES.size() > MAX_PULSES) PULSES.remove(0);
  }

  /** Estado de um pulso para o contorno por post ({@code ArcanePost}): origem, raio final, cor e idade em ticks (com o parcial). */
  public record PulseView(Vec3 origin, float radius, int rgb, float age) {}

  /** O pulso mais recente (o post desenha so um), ou {@code null} sem pulso vivo. */
  public static PulseView latestView(float partial) {
    if (PULSES.isEmpty()) return null;
    Pulse p = PULSES.get(PULSES.size() - 1);
    return new PulseView(p.origin, p.radius, p.rgb, p.age + partial);
  }

  /** Quantos pulsos estao vivos (diagnostico). */
  public static int active() { return PULSES.size(); }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END) return;
    Minecraft mc = Minecraft.getInstance();
    if (mc.level != lastLevel) {
      PULSES.clear();
      lastLevel = mc.level;
    }
    if (mc.level == null || PULSES.isEmpty() || mc.isPaused()) return;
    float life = PulseMath.lifeTicks();
    PULSES.removeIf(p -> ++p.age > life);
  }

  // ------------------------------------------------------------------ render
  @SubscribeEvent
  public static void render(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PULSES.isEmpty()) return;
    Minecraft mc = Minecraft.getInstance();
    PoseStack pose = event.getPoseStack();
    Vec3 cam = event.getCamera().getPosition();
    float partial = event.getPartialTick();
    double quality = FxSettings.quality();
    float intensity = ClientPrefs.reduceFlashes() ? PulseMath.REDUCED_FLASH_INTENSITY : 1f;
    MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
    Matrix4f m = pose.last().pose();

    // anel e disco: aditivos, COM teste de profundidade (a onda se ve no mundo, a parede a esconde)
    VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
    for (Pulse p : PULSES) drawRing(glow, m, p, cam, p.age + partial, quality, intensity);
    buffers.endBatch(RenderType.lightning());

    // arestas reveladas: aditivas, SEM teste de profundidade (o proposito do Eco e ver o que esta atras da parede)
    VertexConsumer edges = buffers.getBuffer(ArcaneRenderTypes.GLOW_NO_DEPTH);
    int budget = PulseMath.edgeBudget(quality);
    for (Pulse p : PULSES) {
      if (budget <= 0) break;
      budget -= drawEdges(edges, m, p, cam, p.age + partial, budget, intensity);
    }
    buffers.endBatch(ArcaneRenderTypes.GLOW_NO_DEPTH);
  }

  private static float red(int rgb) { return ((rgb >> 16) & 255) / 255f; }

  private static float green(int rgb) { return ((rgb >> 8) & 255) / 255f; }

  private static float blue(int rgb) { return (rgb & 255) / 255f; }

  /** Anel (torus largo e macio mais um nucleo fino e claro) e disco fino aditivo atras dele, no plano horizontal da origem. */
  private static void drawRing(VertexConsumer out, Matrix4f m, Pulse p, Vec3 cam, float age, double quality, float intensity) {
    float alpha = PulseMath.ringAlpha(age) * intensity;
    float ring = PulseMath.radiusAt(age, p.radius);
    if (alpha <= 0.01f || ring < 0.3f) return;
    float cx = (float) (p.origin.x - cam.x), cy = (float) (p.origin.y - cam.y), cz = (float) (p.origin.z - cam.z);
    int n = PulseMath.ringSegments(quality);
    float half = PulseMath.bandHalfWidth(p.radius);
    float r = red(p.rgb), g = green(p.rgb), b = blue(p.rgb);
    drawTorus(out, m, cx, cy, cz, ring, half, n, r, g, b, alpha * BODY_ALPHA);
    int core = RainCloudShape.mixRgb(p.rgb, 0xFFFFFF, CORE_WHITE);
    drawTorus(out, m, cx, cy, cz, ring, half * CORE_THICKNESS, n, red(core), green(core), blue(core), alpha * CORE_ALPHA);
    drawDisc(out, m, cx, cy, cz, ring, p.radius, n, r, g, b, alpha * DISC_ALPHA);
  }

  /** Faixa de torus: tubo de raio {@code tube} em volta do circulo de raio {@code ring}; as faces de cima e de baixo do tubo sao mais fracas. */
  private static void drawTorus(VertexConsumer out, Matrix4f m, float cx, float cy, float cz, float ring, float tube, int n,
                                float r, float g, float b, float a) {
    int tubeSegments = PulseMath.TUBE_SEGMENTS;
    for (int i = 0; i < n; i++) {
      double t0 = Math.PI * 2.0 * i / n, t1 = Math.PI * 2.0 * (i + 1) / n;
      float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0), c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
      for (int j = 0; j < tubeSegments; j++) {
        double f0 = Math.PI * 2.0 * j / tubeSegments, f1 = Math.PI * 2.0 * (j + 1) / tubeSegments;
        float rad0 = ring + tube * (float) Math.cos(f0), rad1 = ring + tube * (float) Math.cos(f1);
        float y0 = cy + tube * (float) Math.sin(f0), y1 = cy + tube * (float) Math.sin(f1);
        float a0 = a * (1f - 0.7f * (float) Math.abs(Math.sin(f0))), a1 = a * (1f - 0.7f * (float) Math.abs(Math.sin(f1)));
        out.vertex(m, cx + rad0 * c0, y0, cz + rad0 * s0).color(r, g, b, a0).endVertex();
        out.vertex(m, cx + rad0 * c1, y0, cz + rad0 * s1).color(r, g, b, a0).endVertex();
        out.vertex(m, cx + rad1 * c1, y1, cz + rad1 * s1).color(r, g, b, a1).endVertex();
        out.vertex(m, cx + rad1 * c0, y1, cz + rad1 * s0).color(r, g, b, a1).endVertex();
      }
    }
  }

  /** Disco fino atras do anel: linhas concentricas com o brilho do rastro ({@link PulseMath#trailGlow}) e da faixa. */
  private static void drawDisc(VertexConsumer out, Matrix4f m, float cx, float cy, float cz, float ring, float finalRadius, int n,
                               float r, float g, float b, float a) {
    float trail = PulseMath.trailLength(finalRadius), half = PulseMath.bandHalfWidth(finalRadius);
    float inner = Math.max(0f, ring - trail * DISC_TRAILS), outer = ring;
    if (outer - inner < 0.05f) return;
    for (int k = 0; k < DISC_ROWS; k++) {
      float r0 = inner + (outer - inner) * k / DISC_ROWS, r1 = inner + (outer - inner) * (k + 1) / DISC_ROWS;
      float a0 = a * rowGlow(r0, ring, trail, half), a1 = a * rowGlow(r1, ring, trail, half);
      for (int i = 0; i < n; i++) {
        double t0 = Math.PI * 2.0 * i / n, t1 = Math.PI * 2.0 * (i + 1) / n;
        float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0), c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
        out.vertex(m, cx + r0 * c0, cy, cz + r0 * s0).color(r, g, b, a0).endVertex();
        out.vertex(m, cx + r0 * c1, cy, cz + r0 * s1).color(r, g, b, a0).endVertex();
        out.vertex(m, cx + r1 * c1, cy, cz + r1 * s1).color(r, g, b, a1).endVertex();
        out.vertex(m, cx + r1 * c0, cy, cz + r1 * s0).color(r, g, b, a1).endVertex();
      }
    }
  }

  private static float rowGlow(float dist, float ring, float trail, float half) {
    return PulseMath.ringMask(dist, ring, half, trail);
  }

  /**
   * Arestas acesas deste pulso, dentro do orcamento restante; devolve quantas desenhou. Cada aresta e uma faixa virada para
   * a camera em duas metades (canto claro e forte, meio mais fraco), assim os cantos das paredes aparecem mais.
   */
  private static int drawEdges(VertexConsumer out, Matrix4f m, Pulse p, Vec3 cam, float age, int budget, float intensity) {
    EdgeSweep.EdgeSet set = p.edges;
    if (set.size() == 0) return 0;
    int[] window = EdgeSweep.window(set, age, budget);
    float r = red(p.rgb), g = green(p.rgb), b = blue(p.rgb);
    int cornerRgb = RainCloudShape.mixRgb(p.rgb2 != 0 ? RainCloudShape.mixRgb(p.rgb, p.rgb2, 0.35f) : p.rgb, 0xFFFFFF, EDGE_CORNER_WHITE);
    float cr = red(cornerRgb), cg = green(cornerRgb), cb = blue(cornerRgb);
    int drawn = 0;
    for (int i = window[0]; i < window[1]; i++) {
      float bright = PulseMath.edgeBrightness(age, set.pass()[i]) * intensity;
      if (bright <= 0.01f) continue;
      int pa = set.a()[i], pb = set.b()[i];
      double ax = p.baseX + EdgeSweep.unpackX(pa) - cam.x, ay = p.baseY + EdgeSweep.unpackY(pa) - cam.y, az = p.baseZ + EdgeSweep.unpackZ(pa) - cam.z;
      double bx = p.baseX + EdgeSweep.unpackX(pb) - cam.x, by = p.baseY + EdgeSweep.unpackY(pb) - cam.y, bz = p.baseZ + EdgeSweep.unpackZ(pb) - cam.z;
      double dx = bx - ax, dy = by - ay, dz = bz - az;
      double mx = (ax + bx) * 0.5, my = (ay + by) * 0.5, mz = (az + bz) * 0.5;
      // lado da faixa: perpendicular a aresta e a direcao da camera ao meio dela
      double sx = dy * mz - dz * my, sy = dz * mx - dx * mz, sz = dx * my - dy * mx;
      double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
      if (len < 1e-6) continue;
      double dist = Math.sqrt(mx * mx + my * my + mz * mz);
      double half = Math.min(EDGE_WIDTH_MAX, EDGE_WIDTH_MIN + EDGE_WIDTH_PER_BLOCK * dist) * 0.5;
      float ux = (float) (sx / len * half), uy = (float) (sy / len * half), uz = (float) (sz / len * half);
      float ea = bright * EDGE_ALPHA, ma = ea * EDGE_MID_FRACTION;
      float fax = (float) ax, fay = (float) ay, faz = (float) az, fbx = (float) bx, fby = (float) by, fbz = (float) bz;
      float fmx = (float) mx, fmy = (float) my, fmz = (float) mz;
      out.vertex(m, fax - ux, fay - uy, faz - uz).color(cr, cg, cb, ea).endVertex();
      out.vertex(m, fax + ux, fay + uy, faz + uz).color(cr, cg, cb, ea).endVertex();
      out.vertex(m, fmx + ux, fmy + uy, fmz + uz).color(r, g, b, ma).endVertex();
      out.vertex(m, fmx - ux, fmy - uy, fmz - uz).color(r, g, b, ma).endVertex();
      out.vertex(m, fmx - ux, fmy - uy, fmz - uz).color(r, g, b, ma).endVertex();
      out.vertex(m, fmx + ux, fmy + uy, fmz + uz).color(r, g, b, ma).endVertex();
      out.vertex(m, fbx + ux, fby + uy, fbz + uz).color(cr, cg, cb, ea).endVertex();
      out.vertex(m, fbx - ux, fby - uy, fbz - uz).color(cr, cg, cb, ea).endVertex();
      drawn++;
    }
    return drawn;
  }
}
