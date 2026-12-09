package com.arcane.client.post;

import com.arcane.ArcaneMod;
import com.arcane.client.ClientPrefs;
import com.arcane.client.compat.RenderCompat;
import com.arcane.client.render.EdgePulseRenderer;
import com.arcane.client.render.PulseMath;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * Post-processamento PROPRIO do mod (decisao 24): instancias de {@link net.minecraft.client.renderer.PostChain} do Arcane,
 * nunca o slot unico de {@code GameRenderer.loadEffect}. Hoje so o contorno do pulso de bordas do Eco
 * ({@code assets/arcane/shaders/post/edge_pulse.json}, programa {@code shaders/program/edge_pulse.*}).
 * <p>
 * Roda em {@code RenderLevelStageEvent.Stage.AFTER_LEVEL} e SO quando ha pulso vivo e {@link RenderCompat#postAllowed()} (opcao
 * {@code postEffects} ligada e sem shaderpack do Oculus). Fora disso, nao custa nada (a cadeia nem e criada) e o pulso segue so
 * pela geometria de {@link EdgePulseRenderer}. A cadeia e criada na primeira vez que e preciso; se falhar (GLSL, recurso), o erro
 * vai ao log uma vez e o post fica desligado ate recarregar os recursos (F3+T), que tambem fecha a cadeia. A janela mudando
 * de tamanho chama {@code resize}.
 * <p>
 * Uniforms SO escalares (ver {@link #UNIFORMS}). O centro do anel e levado ao espaco da camera aqui (matriz do evento), entao o
 * shader mede a distancia real ate o ponto do pulso (tambem em terceira pessoa); sem matriz inversa no shader, so
 * {@code near}, {@code far}, {@code tanHalfFov} e {@code aspect}. O contorno e Sobel na profundidade linear (blocos e entidades)
 * vezes a mascara do anel de {@link PulseMath#ringMask}. NAO visto em jogo.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID, value = Dist.CLIENT)
public final class ArcanePost {
  private static final Logger LOGGER = LogUtils.getLogger();

  /** O JSON da cadeia e o nome do programa do passe (caminhos em assets/arcane/shaders/{post,program}). */
  public static final String EDGE_PULSE_POST = "shaders/post/edge_pulse.json";
  public static final String EDGE_PULSE_PROGRAM = "edge_pulse";

  /** Nomes dos uniforms escalares do programa (o .json do programa e o .fsh declaram exatamente estes, alem de ProjMat e OutSize). */
  public static final String CENTER_X = "CenterX", CENTER_Y = "CenterY", CENTER_Z = "CenterZ";
  public static final String RADIUS = "Radius", BAND = "Band", TRAIL = "Trail";
  public static final String NEAR = "Near", FAR = "Far", TAN_HALF_FOV = "TanHalfFov", ASPECT = "Aspect";
  public static final String INTENSITY = "Intensity", COLOR_R = "ColorR", COLOR_G = "ColorG", COLOR_B = "ColorB";
  public static final List<String> UNIFORMS = List.of(CENTER_X, CENTER_Y, CENTER_Z, RADIUS, BAND, TRAIL, NEAR, FAR,
      TAN_HALF_FOV, ASPECT, INTENSITY, COLOR_R, COLOR_G, COLOR_B);
  /** Nome da amostra de profundidade (auxtarget {@code minecraft:main:depth} do JSON) e da cor. */
  public static final String DEPTH_SAMPLER = "DepthSampler", DIFFUSE_SAMPLER = "DiffuseSampler";

  /** Mesmos pesos do disco da geometria: rastro e faixa na mascara do anel (vem de PulseMath, entao os dois batem). */
  public static final float TRAIL_WEIGHT = PulseMath.TRAIL_WEIGHT, BAND_WEIGHT = PulseMath.BAND_WEIGHT;
  /** Sobel da profundidade linear, relativo a distancia: abaixo de LO nao e borda, acima de HI e borda cheia (provisorio). */
  public static final float EDGE_LO = 0.06f, EDGE_HI = 0.22f;
  /** Ganho do contorno sobre a cor da cena, fracao de branco do brilho e distancia minima na divisao do Sobel (provisorios). */
  public static final float EDGE_GAIN = 1.4f, EDGE_WHITE = 0.35f, MIN_Z = 0.5f;
  /** Profundidade do buffer a partir da qual o pixel e ceu (sem contorno nele). */
  public static final float SKY_DEPTH = 0.9999f;
  /** Constantes que o .fsh repete (const float NOME = valor): ArcanePostAssetsTest compara os dois lados. */
  public static final Map<String, Float> GLSL_CONSTANTS = Map.of(
      "TRAIL_WEIGHT", TRAIL_WEIGHT, "BAND_WEIGHT", BAND_WEIGHT, "EDGE_LO", EDGE_LO, "EDGE_HI", EDGE_HI,
      "EDGE_GAIN", EDGE_GAIN, "EDGE_WHITE", EDGE_WHITE, "SKY_DEPTH", SKY_DEPTH, "MIN_Z", MIN_Z);
  /** O pulso so entra no post com alfa e raio acima disto (mesmos pisos de {@link EdgePulseRenderer}). */
  public static final float MIN_ALPHA = 0.01f, MIN_RING = 0.3f;

  private static ArcanePostChain edgeChain;
  private static boolean failed;
  private static int chainWidth = -1, chainHeight = -1;

  private ArcanePost() {}

  // ------------------------------------------------------------------ contas puras (JUnit)

  /**
   * O post proprio roda agora? So com a opcao {@code postEffects} ligada e sem shaderpack do Oculus ({@link RenderCompat#postAllowed}),
   * com pulso vivo e sem falha anterior da cadeia.
   */
  public static boolean usePost(boolean postEffectsPref, RenderCompat.State state, boolean pulseActive, boolean failedBefore) {
    return RenderCompat.postAllowed(postEffectsPref, state) && pulseActive && !failedBefore;
  }

  /** Intensidade do contorno: alfa do anel, pela metade com "reduzir clarões" (a mesma opcao e o mesmo fator da geometria). */
  public static float intensity(float ringAlpha, boolean reduceFlashes) {
    return ringAlpha * (reduceFlashes ? PulseMath.REDUCED_FLASH_INTENSITY : 1f);
  }

  /** Tangente da metade do FOV vertical a partir do elemento m11 da projecao em perspectiva. */
  public static float tanHalfFov(float projM11) { return 1f / projM11; }

  /** Proporcao largura/altura a partir de m00 e m11 da projecao. */
  public static float aspect(float projM00, float projM11) { return projM11 / projM00; }

  /** Profundidade do buffer (0 a 1) para distancia ao longo do eixo da camera (a mesma conta do .fsh). */
  public static float linearDepth(float depth01, float near, float far) {
    float ndc = depth01 * 2f - 1f;
    return 2f * near * far / (far + near - ndc * (far - near));
  }

  /** Posicao no espaco da camera (frente = -z) do pixel em {@code (u, v)} (0 a 1) com distancia {@code z} (a mesma conta do .fsh). */
  public static Vector3f viewPosition(float u, float v, float z, float tanHalfFov, float aspect, Vector3f out) {
    return out.set((u * 2f - 1f) * tanHalfFov * aspect * z, (v * 2f - 1f) * tanHalfFov * z, -z);
  }

  /** Leva um ponto relativo a camera ao espaco da camera pela matriz do evento (a mesma que a geometria usa). */
  public static Vector3f toView(Matrix4f modelView, double dx, double dy, double dz, Vector3f out) {
    return modelView.transformPosition((float) dx, (float) dy, (float) dz, out);
  }

  // ------------------------------------------------------------------ ciclo de vida

  /** Fecha as cadeias (recarga de recursos) e dá nova chance a uma cadeia que tinha falhado. */
  public static void close() {
    if (edgeChain != null) {
      try {
        edgeChain.close();
      } catch (Throwable t) {
        LOGGER.warn("Arcane post: erro ao fechar a cadeia do pulso", t);
      }
      edgeChain = null;
    }
    failed = false;
    chainWidth = -1;
    chainHeight = -1;
  }

  /** A cadeia do pulso existe agora (diagnostico). */
  public static boolean edgeChainLoaded() { return edgeChain != null; }

  /** A cadeia falhou ao carregar ou rodar e esta desligada ate recarregar os recursos (diagnostico). */
  public static boolean failed() { return failed; }

  private static ArcanePostChain edgeChain(Minecraft mc) {
    if (edgeChain == null) {
      try {
        edgeChain = new ArcanePostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(),
            new ResourceLocation(ArcaneMod.MODID, EDGE_PULSE_POST));
        chainWidth = -1;
        chainHeight = -1;
        LOGGER.info("Arcane post: cadeia do pulso de bordas carregada ({} passes)", edgeChain.passCount());
      } catch (Throwable t) {
        failed = true;
        edgeChain = null;
        LOGGER.error("Arcane post: a cadeia do pulso de bordas nao carregou; o pulso segue so pela geometria ate recarregar os recursos", t);
      }
    }
    return edgeChain;
  }

  // ------------------------------------------------------------------ render

  @SubscribeEvent
  public static void onRenderLevel(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
    EdgePulseRenderer.PulseView view = EdgePulseRenderer.latestView(event.getPartialTick());
    if (!usePost(ClientPrefs.postEffects(), RenderCompat.state(), view != null, failed)) return;
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) return;

    float ring = PulseMath.radiusAt(view.age(), view.radius());
    float intensity = intensity(PulseMath.ringAlpha(view.age()), ClientPrefs.reduceFlashes());
    if (intensity <= MIN_ALPHA || ring < MIN_RING) return;

    ArcanePostChain chain = edgeChain(mc);
    if (chain == null) return;
    try {
      int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
      if (w != chainWidth || h != chainHeight) {
        chain.resize(w, h);
        chainWidth = w;
        chainHeight = h;
      }
      setEdgeUniforms(chain, event, mc, view, ring, intensity);

      RenderSystem.disableBlend();
      RenderSystem.disableDepthTest();
      RenderSystem.resetTextureMatrix();
      chain.process(event.getPartialTick());
      mc.getMainRenderTarget().bindWrite(false);
      RenderSystem.enableDepthTest();
    } catch (Throwable t) {
      failed = true;
      LOGGER.error("Arcane post: o contorno do pulso falhou e foi desligado ate recarregar os recursos", t);
      mc.getMainRenderTarget().bindWrite(false);
      RenderSystem.enableDepthTest();
    }
  }

  private static void setEdgeUniforms(ArcanePostChain chain, RenderLevelStageEvent event, Minecraft mc,
                                      EdgePulseRenderer.PulseView view, float ring, float intensity) {
    Vec3 cam = event.getCamera().getPosition();
    Vec3 o = view.origin();
    Vector3f center = toView(event.getPoseStack().last().pose(), o.x - cam.x, o.y - cam.y, o.z - cam.z, new Vector3f());
    Matrix4f proj = event.getProjectionMatrix();
    chain.setUniform(CENTER_X, center.x);
    chain.setUniform(CENTER_Y, center.y);
    chain.setUniform(CENTER_Z, center.z);
    chain.setUniform(RADIUS, ring);
    chain.setUniform(BAND, PulseMath.bandHalfWidth(view.radius()));
    chain.setUniform(TRAIL, PulseMath.trailLength(view.radius()));
    chain.setUniform(NEAR, GameRenderer.PROJECTION_Z_NEAR);
    chain.setUniform(FAR, mc.gameRenderer.getDepthFar());
    chain.setUniform(TAN_HALF_FOV, tanHalfFov(proj.m11()));
    chain.setUniform(ASPECT, aspect(proj.m00(), proj.m11()));
    chain.setUniform(INTENSITY, intensity);
    chain.setUniform(COLOR_R, ((view.rgb() >> 16) & 255) / 255f);
    chain.setUniform(COLOR_G, ((view.rgb() >> 8) & 255) / 255f);
    chain.setUniform(COLOR_B, (view.rgb() & 255) / 255f);
  }

  /** Fecha as cadeias ao recarregar recursos (F3+T, troca de pacote): o GLSL e os alvos sao refeitos na proxima vez. */
  @Mod.EventBusSubscriber(modid = ArcaneMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
  public static final class Reload {
    private Reload() {}

    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((ResourceManagerReloadListener) manager -> close());
    }
  }
}
