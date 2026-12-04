package com.arcane.client.render;

import com.arcane.entity.GrimoireEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Grimorio flutuante: usa o modelo de livro vanilla com textura propria, girando e folheando. */
public class GrimoireRenderer extends EntityRenderer<GrimoireEntity> {
  private static final ResourceLocation TEXTURE = new ResourceLocation("arcane", "textures/entity/grimoire.png");
  private static final int FRAMES = 8;
  /** [estagio-1][quadro]: o brilho varre a capa e as runas pulsam (tools/gen_art_anim.py). */
  private static final ResourceLocation[][] COVERS = new ResourceLocation[4][FRAMES];

  static {
    for (int s = 0; s < 4; s++) {
      for (int f = 0; f < FRAMES; f++) {
        COVERS[s][f] = new ResourceLocation("arcane", "textures/entity/grimoire_s" + (s + 1) + "_f" + f + ".png");
      }
    }
  }

  /** Estagios 1-4 mudam a capa; do 5 em diante usa a capa mais elaborada e cresce um pouco. */
  private static ResourceLocation cover(int stage, float time) {
    int frame = Math.floorMod((int) (time / 3f), FRAMES);
    return COVERS[Math.min(COVERS.length, Math.max(1, stage)) - 1][frame];
  }
  private final BookModel book;

  public GrimoireRenderer(EntityRendererProvider.Context context) {
    super(context);
    this.book = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    // Sem sombra: a sombra sai na posicao real da entidade, que em uso fica ao lado do dono e longe do livro desenhado
    // (era a "sombra estranha acima da bancada" do teste de 30 nov, quando o dono estava junto da bancada).
    this.shadowRadius = 0.0f;
  }

  @Override
  public void render(GrimoireEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
    float time = entity.tickCount + partialTick;
    if (entity.renderMode() == GrimoireEntity.RenderMode.FALLEN) {
      renderFallen(entity, time, pose, buffers, light);
      super.render(entity, yaw, partialTick, pose, buffers, light);
      return;
    }
    if (entity.renderMode() == GrimoireEntity.RenderMode.DESK) {
      renderOnDesk(entity, time, partialTick, pose, buffers, light);
      super.render(entity, yaw, partialTick, pose, buffers, light);
      return;
    }
    pose.pushPose();
    follow(entity, partialTick, pose);
    pose.translate(0.0, 0.4 + Mth.sin(time * 0.08f) * 0.08, 0.0);
    pose.mulPose(Axis.YP.rotationDegrees(-time * 1.5f));
    pose.mulPose(Axis.ZP.rotationDegrees(80.0f));
    int stage = entity.visualStage();
    // Nivel 1: livrinho. Nivel 2: livro normal. Do 3 em diante cresce aos poucos e ganha paginas em volta.
    float size = stage <= 1 ? 0.5f : stage == 2 ? 0.8f : 0.8f + Math.min(5, Math.max(0, stage - 4)) * 0.05f;
    pose.scale(size, size, size);

    // Livro aberto e quieto; so folheia (uma vez) quando o dono escolhe entre as magias.
    long left = entity.flipUntil() - (entity.level() == null ? 0L : entity.level().getGameTime());
    float flipA = 0f;
    if (left > 0) {
      float p = 1f - (left - partialTick) / (float) GrimoireEntity.FLIP_TICKS;
      flipA = Mth.clamp(p * 1.6f - 0.3f, 0f, 1f);
    }
    book.setupAnim(time, flipA, 0f, 0.95f);

    if (stage < 6) { // do estagio 6 em diante so ficam as paginas e os aneis (o livro "se desfaz")
      VertexConsumer consumer = buffers.getBuffer(book.renderType(cover(stage, time)));
      book.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
    }
    pose.popPose();
    pose.pushPose();
    follow(entity, partialTick, pose);
    renderOrbit(entity, time, pose, buffers, stage);
    pose.popPose();
    super.render(entity, yaw, partialTick, pose, buffers, light);
  }

  /** Grimorio caido: livro fechado deitado no chao, parado onde a entidade esta (nunca segue o dono). */
  private void renderFallen(GrimoireEntity entity, float time, PoseStack pose, MultiBufferSource buffers, int light) {
    int stage = entity.visualStage();
    pose.pushPose();
    pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
    pose.translate(0.0, 0.05, 0.0);
    pose.mulPose(Axis.ZP.rotationDegrees(90.0f));
    float size = stage <= 1 ? 0.6f : 0.85f;
    pose.scale(size, size, size);
    book.setupAnim(time, 0f, 0f, 0f); // fechado
    VertexConsumer consumer = buffers.getBuffer(book.renderType(cover(Math.min(stage, 4), time)));
    book.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
    pose.popPose();
  }

  /**
   * Livro pousado na bancada: aberto e quieto sobre o tampo. Enquanto a pena escreve (1 s por glifo), uma pena vai e
   * vem sobre as paginas, as paginas viram de vez em quando e pingos de tinta saem da ponta (as particulas vem do servidor).
   */
  private void renderOnDesk(GrimoireEntity entity, float time, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
    long now = entity.level() == null ? 0L : entity.level().getGameTime();
    boolean writing = entity.writingUntil() > now;
    int stage = entity.visualStage();
    pose.pushPose();
    pose.translate(0.0, 0.08, 0.0);
    pose.mulPose(Axis.ZP.rotationDegrees(90.0f));
    pose.mulPose(Axis.XP.rotationDegrees(0.0f));
    float size = stage <= 1 ? 0.6f : 0.85f;
    pose.scale(size, size, size);
    float flip = writing ? (Mth.sin(time * 0.15f) * 0.5f + 0.5f) * 0.35f : 0f;
    book.setupAnim(time, flip, 0f, 1.2f);
    if (stage < 6) {
      VertexConsumer consumer = buffers.getBuffer(book.renderType(cover(stage, time)));
      book.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
    }
    pose.popPose();
    if (writing) {
      // a pena: desliza de um lado a outro da pagina, inclinada, com a ponta tocando o papel
      pose.pushPose();
      float sx = Mth.sin(time * 0.55f) * 0.18f, sz = Mth.cos(time * 0.23f) * 0.08f;
      pose.translate(0.12 + sx, 0.32 + Math.abs(Mth.sin(time * 1.1f)) * 0.03, sz);
      pose.mulPose(Axis.YP.rotationDegrees(35f));
      pose.mulPose(Axis.ZP.rotationDegrees(-30f + Mth.sin(time * 1.1f) * 6f));
      pose.scale(0.55f, 0.55f, 0.55f);
      net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FEATHER),
          net.minecraft.world.item.ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
      pose.popPose();
    }
  }

  /** Estado suavizado de cada livro (posicao no mundo e direcao da visao), atualizado a cada quadro. */
  private static final class Smooth {
    double x, y, z;
    float yaw;
    long lastMs;
    boolean init;
  }

  private static final java.util.Map<Integer, Smooth> SMOOTH = new java.util.HashMap<>();
  /** Constante de tempo do atraso (s): quanto maior, mais o livro "arrasta" atras da visao. */
  private static final double FOLLOW_TAU = 0.22;

  /**
   * Move o livro para onde ele deve ficar em relacao ao dono, com suavizacao exponencial por tempo real (ease in/out):
   * acompanha a posicao e a direcao da visao com um pequeno atraso, sem saltos de um tick para o outro.
   */
  private static void follow(GrimoireEntity entity, float partial, PoseStack pose) {
    var mc = net.minecraft.client.Minecraft.getInstance();
    var ownerId = entity.ownerUuid().orElse(null);
    net.minecraft.world.entity.player.Player owner = ownerId == null || mc.level == null ? null : mc.level.getPlayerByUUID(ownerId);
    if (owner == null) return;
    Smooth s = SMOOTH.computeIfAbsent(entity.getId(), id -> new Smooth());
    if (SMOOTH.size() > 64) SMOOTH.keySet().removeIf(id -> mc.level.getEntity(id) == null);
    double ox = Mth.lerp(partial, owner.xo, owner.getX()), oy = Mth.lerp(partial, owner.yo, owner.getY()), oz = Mth.lerp(partial, owner.zo, owner.getZ());
    float viewYaw = Mth.rotLerp(partial, owner.yHeadRotO, owner.yHeadRot);
    boolean first = owner == mc.player && mc.options.getCameraType().isFirstPerson();
    double eye = owner.getEyeHeight();

    long now = net.minecraft.Util.getMillis();
    double dt = s.init ? Math.min(0.1, (now - s.lastMs) / 1000.0) : 1.0;
    s.lastMs = now;
    double k = 1.0 - Math.exp(-dt / FOLLOW_TAU);
    if (!s.init) { s.x = ox; s.y = oy + eye; s.z = oz; s.yaw = viewYaw; s.init = true; k = 1.0; }
    // direcao suavizada (com volta de angulo)
    s.yaw += (float) (Mth.wrapDegrees(viewYaw - s.yaw) * k);
    double rad = Math.toRadians(s.yaw);
    double fwdX = -Math.sin(rad), fwdZ = Math.cos(rad), rightX = -Math.cos(rad), rightZ = -Math.sin(rad);
    // primeira pessoa: a frente e a direita, perto da mao; terceira: ao lado do ombro
    double side = first ? 0.85 : 1.05, ahead = first ? 0.95 : 0.25, up = first ? eye - 0.25 : eye * 0.9 + 0.1;
    double tx = ox + rightX * side + fwdX * ahead, ty = oy + up, tz = oz + rightZ * side + fwdZ * ahead;
    // Paginas infinitas (nivel 7): giram em halo ACIMA da cabeca quando ha espaco livre; sem espaco, ao lado do ombro.
    if (entity.visualStage() >= 7 && mc.level != null) {
      var head = new net.minecraft.world.phys.AABB(ox - 0.6, oy + eye + 0.1, oz - 0.6, ox + 0.6, oy + eye + 1.7, oz + 0.6);
      if (mc.level.noCollision(head)) {
        tx = ox; ty = oy + eye + 0.95; tz = oz;
      } else {
        ty = oy + eye * 0.75; // sem espaco em cima: mais baixo, ao lado
      }
    }
    s.x += (tx - s.x) * k;
    s.y += (ty - s.y) * k;
    s.z += (tz - s.z) * k;
    double ex = Mth.lerp(partial, entity.xo, entity.getX()), ey = Mth.lerp(partial, entity.yo, entity.getY()), ez = Mth.lerp(partial, entity.zo, entity.getZ());
    pose.translate(s.x - ex, s.y - ey - 0.4, s.z - ez);
  }

  private static final ResourceLocation PAGE = new ResourceLocation("arcane", "textures/entity/grimoire_page.png");

  /**
   * Extras 3D do grimorio: paginas soltas em orbita (mais paginas a cada estagio), anel de runas luminoso girando
   * na horizontal e, do estagio 3 em diante, um segundo anel inclinado em volta do livro.
   */
  private void renderOrbit(GrimoireEntity entity, float time, PoseStack pose, MultiBufferSource buffers, int stage) {
    // perto da camera (primeira pessoa) as paginas tampariam a tela: so o livro aparece
    if (this.entityRenderDispatcher.distanceToSqr(entity) < 0.6 * 0.6) return;
    if (stage < 3) return; // niveis 1 e 2: so o livro
    int pages = stage >= 7 ? 26 : 2 + (stage - 2) * 2;
    pose.pushPose();
    pose.translate(0.0, 0.45 + Mth.sin(time * 0.08f) * 0.08, 0.0);
    VertexConsumer pageBuf = buffers.getBuffer(RenderType.entityCutoutNoCull(PAGE));
    for (int i = 0; i < pages; i++) {
      float a = time * 0.035f + i * Mth.TWO_PI / pages;
      float r = (stage >= 7 ? 1.05f : 0.75f) + 0.08f * Mth.sin(time * 0.1f + i);
      float y = 0.15f * Mth.sin(time * 0.06f + i * 1.7f) + (i % 2 == 0 ? 0.12f : -0.1f);
      pose.pushPose();
      pose.translate(Mth.cos(a) * r, y, Mth.sin(a) * r);
      pose.mulPose(Axis.YP.rotationDegrees(-a * 57.2958f + 90f));
      pose.mulPose(Axis.XP.rotationDegrees(20f * Mth.sin(time * 0.07f + i)));
      pose.scale(0.34f, 0.34f, 0.34f);
      quad(pageBuf, pose, LightTexture.FULL_BRIGHT, 255, 255, 255, 255, true);
      pose.popPose();
    }
    VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
    ring(glow, pose, time * 0.9f, 0f, 0.95f, 12, 0.07f, 150, 120, 255, 170);
    if (stage >= 3) {
      pose.pushPose();
      pose.mulPose(Axis.ZP.rotationDegrees(65f));
      ring(glow, pose, -time * 1.3f, 0f, 0.85f, 10, 0.06f, 120, 230, 255, 150);
      pose.popPose();
    }
    if (stage >= 7) { // estagio final: terceiro anel cruzado e um nucleo de luz
      pose.pushPose();
      pose.mulPose(Axis.XP.rotationDegrees(65f));
      ring(glow, pose, time * 1.7f, 0f, 0.95f, 14, 0.06f, 255, 230, 140, 150);
      pose.popPose();
      ring(glow, pose, time * 2.2f, 0f, 0.25f, 6, 0.09f, 255, 255, 255, 200);
    }
    pose.popPose();
  }

  /** Anel de losangos luminosos no plano XZ. */
  private static void ring(VertexConsumer c, PoseStack pose, float spinDeg, float y, float radius, int count, float size,
                           int r, int g, int b, int a) {
    Matrix4f m = pose.last().pose();
    float spin = spinDeg * 0.017453f;
    for (int i = 0; i < count; i++) {
      float ang = spin + i * Mth.TWO_PI / count;
      float cx = Mth.cos(ang) * radius, cz = Mth.sin(ang) * radius;
      float tx = -Mth.sin(ang) * size, tz = Mth.cos(ang) * size; // tangente
      float rx = Mth.cos(ang) * size, rz = Mth.sin(ang) * size;  // radial
      float pulse = 0.6f + 0.4f * Mth.sin(spinDeg * 0.05f + i);
      int al = (int) (a * pulse);
      // losango deitado (visto de cima) e outro em pe (visto de lado): bom de qualquer angulo
      v(c, m, cx + tx, y, cz + tz, r, g, b, al);
      v(c, m, cx + rx, y, cz + rz, r, g, b, al);
      v(c, m, cx - tx, y, cz - tz, r, g, b, al);
      v(c, m, cx - rx, y, cz - rz, r, g, b, al);
      v(c, m, cx + tx, y, cz + tz, r, g, b, al);
      v(c, m, cx, y + size, cz, r, g, b, al);
      v(c, m, cx - tx, y, cz - tz, r, g, b, al);
      v(c, m, cx, y - size, cz, r, g, b, al);
    }
  }

  private static void v(VertexConsumer c, Matrix4f m, float x, float y, float z, int r, int g, int b, int a) {
    c.vertex(m, x, y, z).color(r, g, b, a).endVertex();
  }

  /** Quadrado unitario centrado, com UV completo; double-sided por chamada dupla. */
  private static void quad(VertexConsumer c, PoseStack pose, int light, int r, int g, int b, int a, boolean both) {
    PoseStack.Pose last = pose.last();
    Matrix4f m = last.pose();
    Matrix3f n = last.normal();
    float[][] pts = {{-0.5f, -0.5f, 0, 1}, {0.5f, -0.5f, 1, 1}, {0.5f, 0.5f, 1, 0}, {-0.5f, 0.5f, 0, 0}};
    for (float[] p : pts) {
      c.vertex(m, p[0], p[1], 0f).color(r, g, b, a).uv(p[2], p[3]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0f, 0f, 1f).endVertex();
    }
  }

  @Override
  public ResourceLocation getTextureLocation(GrimoireEntity entity) {
    return cover(entity.visualStage(), entity.tickCount);
  }
}
