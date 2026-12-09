package com.arcane.client.particle;

import com.arcane.execution.ElementVisuals;
import com.arcane.execution.SpellElement;
import com.arcane.fx.ElementFxOptions;
import com.arcane.fx.Fx;
import com.arcane.fx.FxFamilies;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Particula de elemento ({@link Fx}). O movimento (gravidade, atrito, vida, tamanho, espiral, tremeluzir) e a luz vem do
 * json do elemento; o papel ajusta: rastro dura menos e e menor, impacto e maior, decal fica deitado no bloco atingido
 * e esmaece, reacao sobe devagar. Sprites em tons de cinza levam a cor do elemento (ou a cor pedida); os antigos ja sao
 * coloridos.
 *
 * <p>A familia {@link FxFamilies#MIST} (Nuvem de Vapor) tem comportamento proprio: vida longa, cresce, gira devagar,
 * alpha baixo (aparece e some devagar) e nunca e aditiva (branco aditivo estoura em clarao).
 */
public class ElementFxParticle extends TextureSheetParticle {
  // ---- Nuvem de Vapor (mist): numeros provisorios de aparencia, NAO vistos em jogo
  /** Vida em ticks (min inclusivo, max inclusivo): longa, a nuvem demora a dissipar. */
  static final int MIST_MIN_LIFE = 70, MIST_MAX_LIFE = 110;
  /** Tamanho inicial relativo ao tamanho do movimento x escala pedida; e quanto ele cresce ate o fim (multiplicador). */
  static final float MIST_SIZE_BOOST = 1.6f, MIST_GROW_FROM = 0.6f, MIST_GROW_TO = 1.7f;
  /** Giro lento, em radianos por tick (o sinal e sorteado por particula). */
  static final float MIST_ROLL_MIN = 0.004f, MIST_ROLL_MAX = 0.014f;
  /** Alpha no pico (baixo, para as nuvens somarem sem virar parede), e fracoes da vida de aparecer e de sumir. */
  static final float MIST_ALPHA = 0.32f, MIST_FADE_IN = 0.18f, MIST_FADE_OUT = 0.5f;
  /** Atrito por tick e subida lenta (negativo = sobe). */
  static final float MIST_FRICTION = 0.94f, MIST_GRAVITY = -0.0008f;

  /** Brilho somado: luz, raio e auras. Sem escrever profundidade, como as particulas translucidas. */
  public static final ParticleRenderType ADDITIVE = new ParticleRenderType() {
    @Override
    public void begin(BufferBuilder builder, TextureManager textures) {
      RenderSystem.depthMask(false);
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
      builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
    }

    @Override
    public void end(Tesselator tesselator) {
      tesselator.end();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
    }

    @Override
    public String toString() { return "ARCANE_ADDITIVE"; }
  };

  private final SpriteSet sprites;
  private final Fx.Role role;
  private final ElementVisuals.Motion motion;
  private final boolean additive;
  private final int light;
  private final float baseAlpha;
  private final Direction face;
  private final boolean mist;
  private final float mistSize;
  private final float rollSpeed;

  protected ElementFxParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                              SpriteSet sprites, String family, ElementFxOptions o) {
    super(level, x, y, z, dx, dy, dz);
    this.sprites = sprites;
    SpellElement element = SpellElement.byOrdinal(o.element());
    ElementVisuals.Visual visual = element.visual();
    Fx.Role[] roles = Fx.Role.values();
    this.role = roles[Math.floorMod(o.role(), roles.length)];
    this.motion = visual.motion();
    this.mist = FxFamilies.MIST.equals(family);
    this.additive = visual.additive() && role != Fx.Role.DECAL && !mist;
    this.light = visual.light();
    this.face = Direction.from3DDataValue(o.face());

    float jitter = motion.jitter();
    this.xd = dx + (random.nextDouble() - 0.5) * jitter;
    this.yd = dy + (random.nextDouble() - 0.5) * jitter;
    this.zd = dz + (random.nextDouble() - 0.5) * jitter;
    int life = motion.minLife() + random.nextInt(Math.max(1, motion.maxLife() - motion.minLife() + 1));
    float size = motion.size() * o.scale() * (jitter == 0f ? 1f : 0.7f + random.nextFloat() * 0.6f);
    float gravity = motion.gravity();
    switch (role) {
      case TRAIL -> { life = Math.max(3, (int) (life * 0.6f)); size *= 0.8f; gravity *= 0.5f; xd *= 0.3; yd *= 0.3; zd *= 0.3; }
      case IMPACT -> { life = Math.max(4, (int) (life * 0.8f)); size *= 1.25f; }
      case DECAL -> { life = 80 + random.nextInt(30); size = 0.45f * o.scale(); gravity = 0f; xd = yd = zd = 0; }
      case REACTION -> { life = (int) (life * 1.4f) + 8; size *= 1.4f; gravity = -0.01f; }
      default -> { }
    }
    float friction = role == Fx.Role.DECAL ? 0f : motion.friction();
    if (mist) { // nuvem: vida longa, quase parada, sobe de leve; o tamanho vem do cliente (cresce em getQuadSize)
      life = MIST_MIN_LIFE + random.nextInt(MIST_MAX_LIFE - MIST_MIN_LIFE + 1);
      size = motion.size() * o.scale() * MIST_SIZE_BOOST * (0.8f + random.nextFloat() * 0.4f);
      gravity = MIST_GRAVITY;
      friction = MIST_FRICTION;
      xd = dx + (random.nextDouble() - 0.5) * 0.004;
      yd = dy + (random.nextDouble() - 0.5) * 0.004;
      zd = dz + (random.nextDouble() - 0.5) * 0.004;
    }
    this.lifetime = life;
    this.quadSize = size;
    this.mistSize = size;
    this.gravity = gravity;
    this.friction = friction;
    this.hasPhysics = false;
    float spin = MIST_ROLL_MIN + random.nextFloat() * (MIST_ROLL_MAX - MIST_ROLL_MIN);
    this.rollSpeed = mist ? (random.nextBoolean() ? spin : -spin) : 0f;

    int rgb = o.color() >= 0 ? o.color() : visual.color();
    if (o.color() >= 0 || !FxFamilies.PRECOLORED.contains(family)) {
      setColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f);
    }
    this.baseAlpha = mist ? MIST_ALPHA : role == Fx.Role.DECAL ? 0.85f : additive ? 0.7f : 1f; // aditivo mais fraco: sem clarao
    this.alpha = mist ? 0f : baseAlpha; // a nuvem aparece devagar (ver tickMist)
    if (mist) this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
    if (role == Fx.Role.DECAL) this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
    setSpriteFromAge(sprites);
  }

  @Override
  public void tick() {
    super.tick();
    if (removed) return;
    if (mist) {
      tickMist();
      return;
    }
    setSpriteFromAge(sprites);
    if (motion.spiral() != 0f && role != Fx.Role.DECAL) {
      double c = Math.cos(motion.spiral()), s = Math.sin(motion.spiral());
      double nx = xd * c - zd * s, nz = xd * s + zd * c;
      xd = nx;
      zd = nz;
    }
    float t = (float) age / lifetime;
    float fade = role == Fx.Role.DECAL ? (t < 0.6f ? 1f : 1f - (t - 0.6f) / 0.4f) : 1f - t * 0.6f;
    float flick = motion.flicker() > 0f ? 1f - motion.flicker() * random.nextFloat() : 1f;
    this.alpha = baseAlpha * fade * flick;
  }

  /** Nuvem: gira devagar, troca de quadro e aparece/some devagar (o tamanho cresce em {@link #getQuadSize}). */
  private void tickMist() {
    setSpriteFromAge(sprites);
    oRoll = roll;
    roll += rollSpeed;
    this.alpha = baseAlpha * mistFade((float) age / lifetime);
  }

  /** Curva de aparecer e sumir da nuvem: 0 no nascimento, 1 no meio, 0 no fim. */
  static float mistFade(float t) {
    float in = Mth.clamp(t / MIST_FADE_IN, 0f, 1f);
    float out = Mth.clamp((1f - t) / MIST_FADE_OUT, 0f, 1f);
    float a = Math.min(in, out);
    return a * a * (3f - 2f * a); // smoothstep
  }

  /** Multiplicador de tamanho da nuvem ao longo da vida (t de 0 a 1): cresce, rapido no inicio e devagar no fim. */
  static float mistGrowth(float t) {
    float c = Mth.clamp(t, 0f, 1f);
    float e = 1f - (1f - c) * (1f - c);
    return MIST_GROW_FROM + (MIST_GROW_TO - MIST_GROW_FROM) * e;
  }

  @Override
  public float getQuadSize(float partial) {
    if (!mist) return super.getQuadSize(partial);
    return mistSize * mistGrowth((age + partial) / lifetime);
  }

  @Override
  public void render(VertexConsumer buffer, Camera camera, float partial) {
    if (role != Fx.Role.DECAL) {
      super.render(buffer, camera, partial);
      return;
    }
    // decal: quadrado deitado na face atingida, olhando para fora dela (os dois lados, para nao sumir de costas)
    Vec3 cam = camera.getPosition();
    float px = (float) (Mth.lerp(partial, xo, x) - cam.x);
    float py = (float) (Mth.lerp(partial, yo, y) - cam.y);
    float pz = (float) (Mth.lerp(partial, zo, z) - cam.z);
    Quaternionf q = face.getRotation(); // UP -> a face; o quadrado base fica no plano XZ
    q.rotateY(roll);
    Vector3f[] corners = {new Vector3f(-1, 0, -1), new Vector3f(-1, 0, 1), new Vector3f(1, 0, 1), new Vector3f(1, 0, -1)};
    for (Vector3f v : corners) v.mul(quadSize).rotate(q).add(px, py, pz);
    float u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
    int lc = getLightColor(partial);
    vertex(buffer, corners[0], u1, v1, lc);
    vertex(buffer, corners[1], u1, v0, lc);
    vertex(buffer, corners[2], u0, v0, lc);
    vertex(buffer, corners[3], u0, v1, lc);
    vertex(buffer, corners[3], u0, v1, lc);
    vertex(buffer, corners[2], u0, v0, lc);
    vertex(buffer, corners[1], u1, v0, lc);
    vertex(buffer, corners[0], u1, v1, lc);
  }

  private void vertex(VertexConsumer b, Vector3f p, float u, float v, int light) {
    b.vertex(p.x(), p.y(), p.z()).uv(u, v).color(rCol, gCol, bCol, alpha).uv2(light).endVertex();
  }

  @Override
  public ParticleRenderType getRenderType() {
    return additive ? ADDITIVE : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }

  @Override
  protected int getLightColor(float partialTick) {
    if (light >= 15) return LightTexture.FULL_BRIGHT;
    BlockPos pos = BlockPos.containing(x, y, z);
    int packed = level.hasChunkAt(pos) ? net.minecraft.client.renderer.LevelRenderer.getLightColor(level, pos) : 0;
    int block = Math.max(LightTexture.block(packed), light);
    return LightTexture.pack(block, LightTexture.sky(packed));
  }

  public static class Provider implements ParticleProvider<ElementFxOptions> {
    private final SpriteSet sprites;
    private final String family;

    public Provider(SpriteSet sprites, String family) {
      this.sprites = sprites;
      this.family = family;
    }

    @Override
    public Particle createParticle(ElementFxOptions o, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
      return new ElementFxParticle(level, x, y, z, dx, dy, dz, sprites, family, o);
    }
  }
}
