package com.arcane.client.render;

import com.arcane.ArcaneMod;
import com.arcane.client.render.model.PlayfulShadowModel;
import com.arcane.network.packet.S2CPlayfulShadowPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sombra Brincalhona, so no cliente (nenhuma entidade no servidor): um bichinho de sombra, o modelo do Blockbench
 * {@code models/entity/playful_shadow.json}, pula ao redor da entidade alvo. Estado por id da entidade, vindo de
 * {@link S2CPlayfulShadowPacket} (um pacote por ativacao). Tres fases ({@link ShadowMotion.Phase}):
 * <ol>
 *   <li><b>Sobe:</b> em {@link ShadowMotion#WINDUP_TICKS} ticks cresce do chao (escala 0 a 1).</li>
 *   <li><b>Pula:</b> orbita o alvo, pula e achata ao pousar, balanca orelhas e cauda, pisca e olha para o alvo de vez em quando.</li>
 *   <li><b>Some:</b> nos ultimos {@link ShadowMotion#RESOLVE_TICKS} ticks achata e afunda no chao.</li>
 * </ol>
 * O corpo e desenhado translucido na cor do elemento da magia; os olhos, numa segunda passada emissiva
 * ({@link RenderType#eyes}), so eles. A sombra some quando a duracao acaba, a entidade some ou morre, ou o mundo muda.
 * Numeros provisorios em {@link ShadowMotion} e aqui. NAO visto em jogo.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID, value = Dist.CLIENT)
public final class PlayfulShadowRenderer {
  /** Sombras vivas ao mesmo tempo (a mais antiga sai). */
  public static final int MAX_SHADOWS = 64;
  /** Escala do modelo (10 px de altura viram cerca de 0,75 bloco). */
  public static final float SHADOW_SCALE = 1.2f;
  /** Alfa do corpo e o quanto a cor do elemento e clareada (fracao de branco) antes de multiplicar a textura escura. */
  public static final float BODY_ALPHA = 0.9f, BODY_WHITE = 0.45f;
  /** Fracao de branco da cor dos olhos (emissivos). */
  public static final float EYE_WHITE = 0.6f;
  /** Longe disso do jogador a sombra nao e desenhada. */
  public static final double DRAW_RANGE = 64.0;

  private static final Map<Integer, Shadow> SHADOWS = new LinkedHashMap<>();
  private static ClientLevel lastLevel;
  private static PlayfulShadowModel model;

  private PlayfulShadowRenderer() {}

  private static final class Shadow {
    final int id;
    final int duration;
    final int rgb;
    /** Fase inicial da orbita, da id, para duas sombras nao andarem juntas. */
    final double phase;
    int age;

    Shadow(S2CPlayfulShadowPacket p) {
      this.id = p.entityId();
      this.duration = p.ticks();
      this.rgb = p.rgb();
      this.phase = (Math.floorMod(p.entityId() * 2654435761L, 1000L) / 1000.0) * Math.PI * 2.0;
    }
  }

  // ------------------------------------------------------------------ pacote
  /** Pacote novo para o mesmo id substitui a sombra (renovacao). */
  public static void start(S2CPlayfulShadowPacket p) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) return;
    SHADOWS.remove(p.entityId());
    SHADOWS.put(p.entityId(), new Shadow(p));
    while (SHADOWS.size() > MAX_SHADOWS) {
      Iterator<Integer> oldest = SHADOWS.keySet().iterator();
      oldest.next();
      oldest.remove();
    }
  }

  /** Quantas sombras estao vivas (diagnostico). */
  public static int active() { return SHADOWS.size(); }

  // ------------------------------------------------------------------ tick
  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END) return;
    Minecraft mc = Minecraft.getInstance();
    ClientLevel level = mc.level;
    if (level != lastLevel) {
      SHADOWS.clear();
      lastLevel = level;
    }
    if (SHADOWS.isEmpty()) {
      model = null; // reasseia na proxima vez (as camadas do modelo podem ter sido recarregadas)
      return;
    }
    if (level == null || mc.isPaused()) return;
    Iterator<Shadow> it = SHADOWS.values().iterator();
    while (it.hasNext()) {
      Shadow s = it.next();
      s.age++;
      Entity target = level.getEntity(s.id);
      if (s.age >= s.duration || target == null || target.isRemoved() || (target instanceof LivingEntity l && !l.isAlive())) it.remove();
    }
  }

  // ------------------------------------------------------------------ render
  @SubscribeEvent
  public static void render(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || SHADOWS.isEmpty()) return;
    Minecraft mc = Minecraft.getInstance();
    ClientLevel level = mc.level;
    if (level == null) return;
    if (model == null) model = new PlayfulShadowModel(mc.getEntityModels().bakeLayer(PlayfulShadowModel.LAYER));
    PoseStack pose = event.getPoseStack();
    Vec3 cam = event.getCamera().getPosition();
    float partial = event.getPartialTick();
    MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

    // passada 1: corpo translucido
    for (Shadow s : SHADOWS.values()) {
      Entity target = level.getEntity(s.id);
      if (target == null) continue;
      int tint = RainCloudShape.mixRgb(s.rgb, 0xFFFFFF, BODY_WHITE);
      VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(PlayfulShadowModel.TEXTURE));
      if (!place(pose, cam, partial, s, target)) continue;
      int light = LevelRenderer.getLightColor(level, BlockPos.containing(target.getX(), target.getY() + 0.5, target.getZ()));
      model.animate(s.age + partial);
      model.renderBody(pose, vc, light, OverlayTexture.NO_OVERLAY, red(tint), green(tint), blue(tint), BODY_ALPHA);
      pose.popPose();
    }
    buffers.endBatch(RenderType.entityTranslucent(PlayfulShadowModel.TEXTURE));
    // passada 2: olhos emissivos
    for (Shadow s : SHADOWS.values()) {
      Entity target = level.getEntity(s.id);
      if (target == null) continue;
      int tint = RainCloudShape.mixRgb(s.rgb, 0xFFFFFF, EYE_WHITE);
      VertexConsumer vc = buffers.getBuffer(RenderType.eyes(PlayfulShadowModel.TEXTURE));
      if (!place(pose, cam, partial, s, target)) continue;
      model.animate(s.age + partial);
      model.renderEyes(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, red(tint), green(tint), blue(tint), 1f);
      pose.popPose();
    }
    buffers.endBatch(RenderType.eyes(PlayfulShadowModel.TEXTURE));
  }

  /**
   * Empilha a pose da sombra (deixa um {@code pushPose} aberto; o chamador faz {@code popPose}) e devolve true; false, sem
   * empilhar nada, quando ela esta invisivel ou longe.
   */
  private static boolean place(PoseStack pose, Vec3 cam, float partial, Shadow s, Entity target) {
    float t = s.age + partial;
    float scale = ShadowMotion.scale(t, s.duration);
    if (scale <= 0.001f) return false;
    Vec3 at = target.getPosition(partial);
    if (cam.distanceToSqr(at) > DRAW_RANGE * DRAW_RANGE) return false;
    double[] off = ShadowMotion.orbitOffset(t, s.phase);
    double y = at.y + ShadowMotion.hopHeight(t, s.duration) - ShadowMotion.sink(t, s.duration);
    float xz = SHADOW_SCALE * scale * ShadowMotion.scaleXZ(t, s.duration);
    float sy = SHADOW_SCALE * scale * ShadowMotion.scaleY(t, s.duration);
    pose.pushPose();
    pose.translate(at.x + off[0] - cam.x, y - cam.y, at.z + off[1] - cam.z);
    pose.mulPose(Axis.YP.rotationDegrees(180f - ShadowMotion.yawDegrees(t, s.phase)));
    pose.scale(-1f, -1f, 1f); // como o renderer de criaturas do jogo base: o modelo e escrito de cabeca para baixo
    pose.scale(xz, sy, xz);
    pose.translate(0f, -1.501f, 0f);
    return true;
  }

  private static float red(int rgb) { return ((rgb >> 16) & 255) / 255f; }

  private static float green(int rgb) { return ((rgb >> 8) & 255) / 255f; }

  private static float blue(int rgb) { return (rgb & 255) / 255f; }
}
