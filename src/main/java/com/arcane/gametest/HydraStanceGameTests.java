package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.entity.HydraEntity;
import com.arcane.entity.HydraStance;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Apoios das patas da Hidra: o corpo acompanha a media da altura dos apoios (nao fica flutuando) e a pata so troca de
 * apoio depois do limite de passo, com a troca interpolada. Logica pura de {@link HydraStance} (o mesmo codigo que o
 * renderer usa), com um terreno de mentira. NAO visto em jogo (so a parte logica).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class HydraStanceGameTests extends GameTestSupport {
  private static final HydraStance.Params P = HydraStance.Params.DEFAULT;

  /** Degrau: chao a 0 ate x = 0 e a 2 depois (em blocos). */
  private static final HydraStance.Ground STEP = (x, z, y) -> x < 0 ? 0 : 2;

  /** Parada em terreno plano, o corpo fica na altura do chao; no degrau, na media das patas, e nunca acima do chao mais alto. */
  @GameTest(template = "empty", batch = "hydra_stance_1", timeoutTicks = 20)
  public static void bodyFollowsTheAverageOfTheFeet(GameTestHelper h) {
    double scale = HydraEntity.scaleFor(14);
    HydraStance flat = new HydraStance();
    flat.update(0, 5, 0, 0f, scale, 1, P, (x, z, y) -> 5);
    h.assertTrue(Math.abs(flat.bodyOffset(5)) < 1e-9, "no plano o corpo nao desloca");
    // a entidade (hitbox 8x) fica no ponto mais alto, a 2; as patas da direita estao no baixo e as da esquerda no alto
    HydraStance st = new HydraStance();
    st.update(-0.01, 2, 0, 180f, scale, 1, P, STEP); // yaw 180: as patas abrem em x, uma metade de cada lado do degrau
    double avg = st.averageGround();
    double lo = 2, hi = 0;
    for (int i = 0; i < HydraStance.LEGS; i++) { lo = Math.min(lo, st.groundY(i)); hi = Math.max(hi, st.groundY(i)); }
    h.assertTrue(hi > lo, "o degrau separa as patas (" + lo + ".." + hi + ")");
    h.assertTrue(Math.abs(avg - (st.groundY(0) + st.groundY(1) + st.groundY(2) + st.groundY(3)) / 4) < 1e-9, "a altura do corpo e a media dos apoios");
    double off = st.bodyOffset(2);
    h.assertTrue(Math.abs(off - (avg - 2)) < 1e-9 && avg < 2 && avg > 0, "o corpo desce da altura da entidade ate a media (" + off + ")");
    // o corpo nunca segue o chao alem de maxFollow escalas (queda longa: nao some no chao nem voa)
    HydraStance fall = new HydraStance();
    fall.update(0, 100, 0, 0f, scale, 1, P, (x, z, y) -> 0);
    h.assertTrue(Math.abs(fall.bodyOffset(100)) <= P.maxFollow() * scale + 1e-9, "o corpo limita o quanto segue o chao");
    h.succeed();
  }

  /** A pata so troca de apoio depois do limite de passo; a troca e interpolada e, no fim, o apoio fica a frente do descanso. */
  @GameTest(template = "empty", batch = "hydra_stance_2", timeoutTicks = 20)
  public static void footOnlySwapsPastTheStepLimitAndInterpolates(GameTestHelper h) {
    double scale = HydraEntity.scaleFor(7), limit = P.stepLimit() * scale;
    HydraStance st = new HydraStance();
    HydraStance.Ground flat = (x, z, y) -> 0;
    st.update(0, 0, 0, 0f, scale, 1, P, flat);
    Vec3[] planted = new Vec3[HydraStance.LEGS];
    for (int i = 0; i < HydraStance.LEGS; i++) planted[i] = st.foot(i);
    // anda para frente (+z em yaw 0) menos que o limite: nenhuma pata troca
    double z = 0;
    while (z < limit * 0.8) { z += 0.01 * scale; st.update(0, 0, z, 0f, scale, 1, P, flat); }
    h.assertTrue(st.steps() == 0, "abaixo do limite de passo ninguem troca de apoio");
    for (int i = 0; i < HydraStance.LEGS; i++) h.assertTrue(st.foot(i).equals(planted[i]), "a pata " + i + " continua plantada");
    // passa do limite: troca, sem teleporte (a cada tick a pata anda no maximo o passo total / ticks do passo + folga)
    double maxJump = 0;
    Vec3[] prev = new Vec3[HydraStance.LEGS];
    for (int i = 0; i < HydraStance.LEGS; i++) prev[i] = st.foot(i);
    int simultaneous = 0;
    for (int t = 0; t < 200; t++) {
      z += 0.01 * scale;
      st.update(0, 0, z, 0f, scale, 1, P, flat);
      int up = 0;
      for (int i = 0; i < HydraStance.LEGS; i++) {
        Vec3 f = st.foot(i);
        maxJump = Math.max(maxJump, f.distanceTo(prev[i]));
        prev[i] = f;
        if (st.stepping(i)) up++;
      }
      simultaneous = Math.max(simultaneous, up);
    }
    h.assertTrue(st.steps() > 0, "passou do limite: houve troca de apoio");
    // um passo percorre ~ (limite + avanco) em P.stepTicks() ticks; um salto seria muito maior que isso por tick
    h.assertTrue(maxJump < limit * 2.0 / P.stepTicks() * 1.8 + 0.1 * scale, "a troca e interpolada, sem teletransporte (maior salto por tick " + maxJump + ")");
    h.assertTrue(simultaneous <= 3, "sobram patas no chao (" + simultaneous + " no ar)");
    // depois de andar, cada pata esta perto do descanso (nunca alem de 2 limites)
    for (int i = 0; i < HydraStance.LEGS; i++) {
      double d = Math.hypot(st.restX(i) - st.foot(i).x, st.restZ(i) - st.foot(i).z);
      h.assertTrue(d <= limit * 2.5 + 0.2 * scale, "a pata " + i + " nao ficou para tras (" + d + ")");
    }
    h.succeed();
  }

  /** Parada: os apoios nao se mexem (so o peso desloca o corpo) e um teleporte replanta tudo sem passo. */
  @GameTest(template = "empty", batch = "hydra_stance_3", timeoutTicks = 20)
  public static void standingStillKeepsFeetPlantedAndTeleportReplants(GameTestHelper h) {
    double scale = HydraEntity.scaleFor(10);
    HydraStance st = new HydraStance();
    st.update(0, 0, 0, 30f, scale, 1, P, (x, z, y) -> 0);
    Vec3[] f = new Vec3[HydraStance.LEGS];
    for (int i = 0; i < HydraStance.LEGS; i++) f[i] = st.foot(i);
    for (int t = 0; t < 100; t++) st.update(0, 0, 0, 30f, scale, 1, P, (x, z, y) -> 0);
    for (int i = 0; i < HydraStance.LEGS; i++) h.assertTrue(st.foot(i).equals(f[i]), "parada, a pata " + i + " nao se mexe");
    h.assertTrue(st.steps() == 0, "parada, ninguem troca de apoio");
    st.update(500, 0, 500, 30f, scale, 1, P, (x, z, y) -> 0);
    h.assertTrue(st.steps() == 0, "teleporte replanta sem passo");
    for (int i = 0; i < HydraStance.LEGS; i++) {
      h.assertTrue(Math.hypot(st.restX(i) - st.foot(i).x, st.restZ(i) - st.foot(i).z) < 1e-9, "a pata " + i + " replantou no descanso novo");
    }
    h.succeed();
  }
}
