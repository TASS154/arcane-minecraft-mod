package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.entity.HydraEntity;
import com.arcane.entity.HydraNeck;
import com.arcane.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Mira e escolha de alvo da Hidra: a cabeca que nasce a esquerda pega o alvo da esquerda (e a da direita, o da direita)
 * em qualquer guinada do corpo, com a origem de cada cabeca no ponto de nascimento do pescoco (nao no centro do
 * corpo); e a escolha de alvo mede da hitbox da Hidra ate a hitbox do alvo, nao de centro a centro.
 * NAO visto em jogo (so a parte logica do servidor; a mira visual do pescoco e do cliente).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class HydraAimGameTests extends GameTestSupport {

  private static HydraEntity hydra(GameTestHelper h, int stage, float yaw) {
    HydraEntity hydra = h.spawnWithNoFreeWill(ModEntities.HYDRA.get(), new BlockPos(4, 1, 4));
    hydra.setStage(stage);
    hydra.setInvulnerable(true);
    hydra.yBodyRot = yaw;
    hydra.yBodyRotO = yaw;
    return hydra;
  }

  private static LivingEntity zombie(GameTestHelper h, Vec3 at) {
    var z = EntityType.ZOMBIE.create(h.getLevel());
    z.moveTo(at.x, at.y, at.z, 0f, 0f);
    z.setNoAi(true);
    z.setInvulnerable(true);
    z.setPersistenceRequired();
    h.getLevel().addFreshEntity(z);
    return z;
  }

  /** Esquerda do bicho, de forma independente da conta do mod: cima x frente. */
  private static Vec3 leftOf(float yaw) { return new Vec3(0, 1, 0).cross(Vec3.directionFromRotation(0f, yaw)); }

  private static void aimCase(GameTestHelper h, float yaw) {
    floor(h);
    HydraEntity hydra = hydra(h, 7, yaw);
    Vec3 left = leftOf(yaw);
    double far = hydra.getBbWidth() / 2 + 5;
    LivingEntity onLeft = zombie(h, hydra.position().add(left.scale(far)));
    LivingEntity onRight = zombie(h, hydra.position().add(left.scale(-far)));
    h.runAfterDelay(4, () -> {
      hydra.yBodyRot = yaw;
      hydra.assignHeads(h.getLevel(), java.util.List.of(onLeft, onRight));
      int n = hydra.heads();
      h.assertTrue(n >= 5, "estagio 7 tem varias cabecas (" + n + ")");
      int leftmost = -1, rightmost = -1;
      double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
      for (int i = 0; i < n; i++) {
        if (!hydra.headAlive(i)) continue;
        double side = hydra.headOrigin(i).subtract(hydra.position()).dot(left);
        if (side > hi) { hi = side; leftmost = i; }
        if (side < lo) { lo = side; rightmost = i; }
      }
      h.assertTrue(hi > 0.5 && lo < -0.5, "as cabecas nascem dos dois lados do eixo do corpo (" + lo + " .. " + hi + ")");
      h.assertTrue(hydra.headTarget(leftmost) == onLeft.getId(),
          "a cabeca mais a esquerda (" + leftmost + ") mira o alvo da esquerda, mirou " + hydra.headTarget(leftmost));
      h.assertTrue(hydra.headTarget(rightmost) == onRight.getId(),
          "a cabeca mais a direita (" + rightmost + ") mira o alvo da direita, mirou " + hydra.headTarget(rightmost));
      // nenhuma cabeca da esquerda mira o alvo da direita com folga: a ordem dos alvos acompanha a ordem das cabecas
      double prev = -Double.MAX_VALUE;
      java.util.List<Integer> order = new java.util.ArrayList<>();
      for (int i = 0; i < n; i++) if (hydra.headAlive(i)) order.add(i);
      order.sort(java.util.Comparator.comparingDouble(i -> hydra.headOrigin(i).subtract(hydra.position()).dot(left)));
      for (int i : order) {
        var t = h.getLevel().getEntity(hydra.headTarget(i));
        h.assertTrue(t != null, "toda cabeca viva tem alvo (" + i + ")");
        double ts = t.position().subtract(hydra.position()).dot(left);
        h.assertTrue(ts >= prev - 1e-6, "da direita para a esquerda, os alvos tambem vao da direita para a esquerda (cabeca " + i + ")");
        prev = ts;
      }
      // a origem da cabeca e o ponto de nascimento no ombro: ~2,5 escalas acima do chao, e a boca sai dele
      double sc = HydraEntity.scaleFor(hydra.stage());
      for (int i = 0; i < n; i++) {
        Vec3 origin = hydra.headOrigin(i);
        double up = origin.y - hydra.getY();
        h.assertTrue(up > 2.3 * sc && up < 2.8 * sc, "o nascimento do pescoco " + i + " fica no ombro (" + up + " de " + sc + " escalas)");
        Vec3 mouth = hydra.headPos(i, onLeft.getEyePosition());
        h.assertTrue(mouth.distanceTo(origin) <= sc * 1.2 + 1e-6, "a boca da cabeca " + i + " sai do nascimento do pescoco");
      }
      hydra.discard();
      onLeft.discard();
      onRight.discard();
      h.succeed();
    });
  }

  @GameTest(template = "empty", batch = "hydra_aim_1", timeoutTicks = 80)
  public static void leftHeadAimsLeftTargetFacingSouth(GameTestHelper h) { aimCase(h, 0f); }

  @GameTest(template = "empty", batch = "hydra_aim_2", timeoutTicks = 80)
  public static void leftHeadAimsLeftTargetFacingDiagonal(GameTestHelper h) { aimCase(h, 135f); }

  @GameTest(template = "empty", batch = "hydra_aim_3", timeoutTicks = 80)
  public static void leftHeadAimsLeftTargetFacingWest(GameTestHelper h) { aimCase(h, -90f); }

  /** A escolha de alvo mede hitbox contra hitbox: um alvo cujo centro esta alem do alcance, mas cuja caixa esta dentro, entra. */
  @GameTest(template = "empty", batch = "hydra_aim_4", timeoutTicks = 80)
  public static void targetChoiceUsesTheRealHitbox(GameTestHelper h) {
    floor(h);
    HydraEntity hydra = hydra(h, 7, 0f);
    double half = hydra.getBbWidth() / 2;
    h.assertTrue(Math.abs(hydra.getBbWidth() - 1.6f * HydraEntity.hitScaleFor(7)) < 1e-3,
        "a hitbox da Hidra e a base escalada pelo estagio (" + hydra.getBbWidth() + ")");
    double range = 10;
    // A: centro a range + 3 (fora do alcance por centro), mas a caixa esta a ~range - 3,7 da caixa da Hidra: dentro
    LivingEntity inside = zombie(h, hydra.position().add(range + 3, 0, 0));
    // B: a caixa esta a range + 2 da caixa da Hidra: fora
    LivingEntity outside = zombie(h, hydra.position().add(0, 0, half + 0.3 + range + 2));
    h.runAfterDelay(4, () -> {
      var foes = hydra.foesWithinGap(range);
      h.assertTrue(inside.distanceTo(hydra) > range, "A esta alem do alcance medido de centro a centro");
      double gap = HydraNeck.boxGap(hydra.getBoundingBox(), inside.getBoundingBox());
      h.assertTrue(Math.abs(gap - (range + 3 - half - 0.3)) < 0.05, "a distancia e a de caixa a caixa (" + gap + ")");
      h.assertTrue(foes.contains(inside), "A entra: a caixa dele esta dentro do alcance");
      h.assertTrue(!foes.contains(outside), "B fica de fora: a caixa dele esta alem do alcance");
      hydra.discard();
      inside.discard();
      outside.discard();
      h.succeed();
    });
  }
}
