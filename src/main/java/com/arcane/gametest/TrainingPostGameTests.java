package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.client.render.model.TrainingPlates;
import com.arcane.entity.ArcaneDummyEntity;
import com.arcane.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Boneco de Treino como poste (revamp visual): o visual (modelo, placas) e so cliente e nao carrega no servidor dedicado; o
 * que se testa aqui e o contrato com o servidor: o nivel de armadura sincronizado (o que o renderer le) manda nas placas
 * (logica pura {@link TrainingPlates}), a armadura continua equipada no servidor e a hitbox nao mudou. Lote proprio:
 * a armadura equipada mexe em atributos.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class TrainingPostGameTests extends GameTestSupport {

  @GameTest(template = "empty", batch = "training_post", timeoutTicks = 80)
  public static void armorTierDrivesThePlatesAndStaysEquippedOnTheServer(GameTestHelper h) {
    floor(h);
    var d = h.spawn(ModEntities.TRAINING_DUMMY.get(), new BlockPos(3, 1, 3));
    int[] expectedPlates = {0, 1, 2, 3};
    h.assertTrue(ArcaneDummyEntity.ARMOR_NAMES.length == TrainingPlates.TIERS, "os niveis do boneco e das placas sao os mesmos");
    double[] armorSteps = new double[4]; // armadura + dureza (netherita tem a mesma armadura do diamante, mas mais dureza)
    for (int tier = 0; tier < 4; tier++) {
      final int t = tier;
      h.runAfterDelay(2 + tier * 4L, () -> {
        d.setArmorTier(t);
        h.runAfterDelay(2, () -> {
          h.assertTrue(d.armorTier() == t, "o nivel sincronizado e " + t + " (" + d.armorTier() + ")");
          h.assertTrue(TrainingPlates.platesFor(d.armorTier()).size() == expectedPlates[t],
              "nivel " + t + " mostra " + expectedPlates[t] + " placa(s) (" + TrainingPlates.platesFor(d.armorTier()) + ")");
          armorSteps[t] = d.getArmorValue() + d.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
          if (t == 0) h.assertTrue(armorSteps[t] == 0, "sem armadura equipada no nivel 0 (" + armorSteps[t] + ")");
          else h.assertTrue(armorSteps[t] > armorSteps[t - 1], "a armadura equipada no servidor cresce com o nivel (" + armorSteps[t - 1] + " -> " + armorSteps[t] + ")");
        });
      });
    }
    h.runAfterDelay(2 + 4 * 4L + 4, h::succeed);
  }

  @GameTest(template = "empty", batch = "training_post")
  public static void hitboxIsStillTheOldOne(GameTestHelper h) {
    floor(h);
    var d = h.spawn(ModEntities.TRAINING_DUMMY.get(), new BlockPos(3, 1, 3));
    h.assertTrue(Math.abs(d.getBbWidth() - 0.6f) < 1e-4f && Math.abs(d.getBbHeight() - 1.95f) < 1e-4f,
        "hitbox 0,6 x 1,95 (" + d.getBbWidth() + " x " + d.getBbHeight() + ")");
    h.assertTrue(d instanceof ArcaneDummyEntity && d.isAlive(), "o boneco continua vivo e e a mesma entidade");
    h.succeed();
  }
}
