package com.arcane.client.post;

import com.arcane.client.compat.RenderCompat;
import com.arcane.client.render.PulseMath;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Decisao "usar post" (predicado puro) e as contas de espaco da camera que o shader repete. */
class ArcanePostTest {
  private static final RenderCompat.State NONE = RenderCompat.State.NONE;
  private static final RenderCompat.State OCULUS_NO_PACK = new RenderCompat.State(false, true, false);
  private static final RenderCompat.State OCULUS_PACK = new RenderCompat.State(false, true, true);

  @Test
  void usePostOnlyWithOptionOnAndNoOculusPack() {
    assertTrue(ArcanePost.usePost(true, NONE, true, false));
    assertTrue(ArcanePost.usePost(true, OCULUS_NO_PACK, true, false), "Oculus sem pack nao atrapalha");
    assertTrue(ArcanePost.usePost(true, new RenderCompat.State(true, false, false), true, false), "Embeddium nao muda o post");
    assertFalse(ArcanePost.usePost(false, NONE, true, false), "opcao postEffects desligada");
    assertFalse(ArcanePost.usePost(false, OCULUS_NO_PACK, true, false));
    assertFalse(ArcanePost.usePost(true, OCULUS_PACK, true, false), "shaderpack do Oculus em uso desliga o post");
    assertFalse(ArcanePost.usePost(false, OCULUS_PACK, true, false));
  }

  @Test
  void usePostNeedsAnActivePulseAndAHealthyChain() {
    assertFalse(ArcanePost.usePost(true, NONE, false, false), "sem pulso vivo, sem custo");
    assertFalse(ArcanePost.usePost(true, NONE, true, true), "cadeia que falhou fica desligada");
  }

  @Test
  void usePostAgreesWithRenderCompatForEveryCombination() {
    for (boolean pref : new boolean[] {false, true}) {
      for (RenderCompat.State s : new RenderCompat.State[] {NONE, OCULUS_NO_PACK, OCULUS_PACK}) {
        assertEquals(RenderCompat.postAllowed(pref, s), ArcanePost.usePost(pref, s, true, false));
      }
    }
  }

  @Test
  void reduceFlashesHalvesTheIntensity() {
    assertEquals(0.8f, ArcanePost.intensity(0.8f, false), 1e-6f);
    assertEquals(0.8f * PulseMath.REDUCED_FLASH_INTENSITY, ArcanePost.intensity(0.8f, true), 1e-6f);
    assertEquals(0.5f, PulseMath.REDUCED_FLASH_INTENSITY, 1e-6f);
    assertEquals(0f, ArcanePost.intensity(0f, true), 1e-6f);
  }

  @Test
  void ringMaskIsOneOnTheRingAndFadesAwayFromIt() {
    float half = PulseMath.bandHalfWidth(20f), trail = PulseMath.trailLength(20f);
    assertEquals(1f, PulseMath.ringMask(12f, 12f, half, trail), 1e-6f, "em cima do anel");
    assertTrue(PulseMath.ringMask(12f + 4f * half, 12f, half, trail) < 0.01f, "bem a frente do anel, nada");
    assertTrue(PulseMath.ringMask(12f - trail, 12f, half, trail) > PulseMath.ringMask(12f - 4f * trail, 12f, half, trail), "o rastro decai para tras");
    assertEquals(PulseMath.trailGlow(trail, trail) * PulseMath.TRAIL_WEIGHT + PulseMath.bandStrength(12f - trail, 12f, half) * PulseMath.BAND_WEIGHT,
        PulseMath.ringMask(12f - trail, 12f, half, trail), 1e-6f);
    assertEquals(PulseMath.TRAIL_WEIGHT, ArcanePost.TRAIL_WEIGHT, 0f, "o post usa o peso de PulseMath");
    assertEquals(PulseMath.BAND_WEIGHT, ArcanePost.BAND_WEIGHT, 0f);
  }

  @Test
  void depthAndScreenReconstructionRoundTripsAPerspectiveProjection() {
    float fovY = (float) Math.toRadians(70), aspect = 16f / 9f, near = 0.05f, far = 512f;
    Matrix4f proj = new Matrix4f().perspective(fovY, aspect, near, far);
    assertEquals((float) Math.tan(fovY / 2), ArcanePost.tanHalfFov(proj.m11()), 1e-5f);
    assertEquals(aspect, ArcanePost.aspect(proj.m00(), proj.m11()), 1e-5f);
    float tan = ArcanePost.tanHalfFov(proj.m11()), asp = ArcanePost.aspect(proj.m00(), proj.m11());
    float[][] points = {{0f, 0f, -5f}, {3f, 2f, -10f}, {-7f, -1.5f, -30f}, {12f, 6f, -80f}, {0.1f, 0.2f, -0.8f}};
    for (float[] p : points) {
      Vector3f clip = proj.transformProject(p[0], p[1], p[2], new Vector3f());
      float depth01 = clip.z * 0.5f + 0.5f, u = clip.x * 0.5f + 0.5f, v = clip.y * 0.5f + 0.5f;
      float z = ArcanePost.linearDepth(depth01, near, far);
      assertEquals(-p[2], z, Math.max(1e-3f, 2e-4f * z * z), "distancia ao longo do eixo");
      Vector3f back = ArcanePost.viewPosition(u, v, z, tan, asp, new Vector3f());
      assertEquals(p[0], back.x, 2e-3f * Math.max(1f, z) , "x no espaco da camera");
      assertEquals(p[1], back.y, 2e-3f * Math.max(1f, z), "y no espaco da camera");
      assertEquals(p[2], back.z, Math.max(1e-3f, 2e-4f * z * z), "z no espaco da camera (frente = -z)");
    }
    assertEquals(near, ArcanePost.linearDepth(0f, near, far), 1e-5f, "plano proximo");
    assertEquals(far, ArcanePost.linearDepth(1f, near, far), 0.5f, "plano distante (ceu)");
  }

  @Test
  void viewSpaceCenterUsesTheEventMatrix() {
    // camera olhando para +x (rotacao de 90 graus em Y): um ponto 5 blocos a frente cai no eixo -z do espaco da camera
    Matrix4f view = new Matrix4f().rotateY((float) Math.toRadians(90));
    Vector3f c = ArcanePost.toView(view, 5.0, 0.0, 0.0, new Vector3f());
    assertEquals(0f, c.x, 1e-5f);
    assertEquals(0f, c.y, 1e-5f);
    assertEquals(-5f, c.z, 1e-5f);
    // ponto na propria camera: o centro no espaco da camera e a origem (primeira pessoa, pulso no peito = proximo da camera)
    Vector3f o = ArcanePost.toView(view, 0.0, 0.0, 0.0, new Vector3f());
    assertEquals(0f, o.length(), 1e-6f);
    // terceira pessoa: o centro fica a frente da camera pela distancia da camera ao jogador, e o shader mede ate ele (nao ate a camera)
    Vector3f third = ArcanePost.toView(new Matrix4f(), 0.0, 0.0, -4.0, new Vector3f());
    assertEquals(4f, third.length(), 1e-5f);
  }
}
