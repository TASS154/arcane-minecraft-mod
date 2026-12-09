package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.entity.GeoAssets;
import com.arcane.entity.HydraEntity;
import com.arcane.entity.HydraLooks;
import com.arcane.entity.StoneCrawlerEntity;
import com.arcane.entity.StoneCrawlers;
import com.arcane.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Modelos do Blockbench integrados: cada Hidra de glifo carrega o modelo e as animacoes do SEU glifo, o Rastejador de Pedra nasce e
 * se comporta, e os blocos e itens tem modelos (JSON do Blockbench) que existem e registram o bloco/item. So a parte logica e de
 * carga: o desenho no cliente (camadas, texturas, animacao) NAO foi visto em jogo.
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class GeoModelGameTests extends GameTestSupport {

  /** Cada glifo (0..6) escolhe um modelo da sua lista, e esse modelo carrega com as animacoes do export. */
  @GameTest(template = "empty", batch = "geo_models_1")
  public static void eachHydraLoadsItsGlyphModel(GameTestHelper h) {
    floor(h);
    for (int glyph = 0; glyph < HydraLooks.GLYPH_MODELS.length; glyph++) {
      HydraEntity hydra = h.spawnWithNoFreeWill(ModEntities.HYDRA.get(), new BlockPos(2 + glyph, 1, 3));
      hydra.setInvulnerable(true);
      hydra.setVariant(glyph);
      h.assertTrue(hydra.variant() == glyph, "glifo " + glyph + " aplicado");
      String name = HydraLooks.modelName(HydraLooks.seedOf(hydra.getUUID()), hydra.variant());
      h.assertTrue(name != null && List.of(HydraLooks.GLYPH_MODELS[glyph]).contains(name), "glifo " + glyph + " escolhe um modelo seu: " + name);
      try {
        var bones = GeoAssets.bones(name);
        h.assertTrue(bones.contains("neck0_0") && bones.contains("head0"), name + ": pescoco e cabeca");
        var clips = GeoAssets.clips(name);
        for (String c : Set.of("idle", "attack", "stunned", "death")) h.assertTrue(clips.contains(c), name + ": animacao " + c);
      } catch (IOException e) {
        h.fail(name + ": " + e.getMessage());
      }
      h.assertTrue(hasResource("/assets/arcane/textures/entity/geo/" + name + ".png") && hasResource("/assets/arcane/textures/entity/geo/" + name + "_glow.png"),
          name + ": textura e camada luminosa");
    }
    // sem glifo: modelo procedural
    h.assertTrue(HydraLooks.modelName(12345L, -1) == null, "sem glifo vale o modelo procedural");
    h.succeed();
  }

  /** A semente sorteia entre o modelo base e as variantes do glifo, sempre o mesmo para a mesma semente. */
  @GameTest(template = "empty", batch = "geo_models_2")
  public static void seedPicksStableModelVariant(GameTestHelper h) {
    for (int glyph = 0; glyph < HydraLooks.GLYPH_MODELS.length; glyph++) {
      java.util.Set<String> seen = new java.util.HashSet<>();
      for (int k = 0; k < 64; k++) {
        long seed = HydraLooks.seedOf(new java.util.UUID(k * 7919L + glyph, k * 104729L));
        String a = HydraLooks.modelName(seed, glyph);
        h.assertTrue(a.equals(HydraLooks.modelName(seed, glyph)), "mesma semente, mesmo modelo");
        seen.add(a);
      }
      h.assertTrue(seen.size() == HydraLooks.GLYPH_MODELS[glyph].length, "glifo " + glyph + " usa todos os seus modelos (" + seen + ")");
    }
    h.succeed();
  }

  /** O Rastejador de Pedra nasce, tem os atributos do config central, morde e o estado de enterrar sincroniza. */
  @GameTest(template = "empty", batch = "geo_models_3")
  public static void stoneCrawlerSpawnsAndBites(GameTestHelper h) {
    floor(h);
    StoneCrawlerEntity c = h.spawn(ModEntities.STONE_CRAWLER.get(), new BlockPos(3, 1, 3));
    h.assertTrue(c.getAttributeBaseValue(Attributes.MAX_HEALTH) == StoneCrawlers.HEALTH, "vida do config central");
    h.assertTrue(c.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) == StoneCrawlers.ATTACK, "dano do config central");
    h.assertTrue(c.getBbWidth() == StoneCrawlers.WIDTH && c.getBbHeight() == StoneCrawlers.HEIGHT, "hitbox do config central");
    h.assertTrue(!c.burrowed(), "nasce na superficie");
    c.setBurrowTicks(10);
    h.assertTrue(c.burrowed() && c.burrowTicks() == 10, "enterrado");
    c.setBurrowTicks(0);
    var foe = h.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.HUSK, new BlockPos(4, 1, 3));
    foe.setInvulnerable(false);
    float before = foe.getHealth();
    h.assertTrue(c.doHurtTarget(foe), "morde");
    h.assertTrue(foe.getHealth() < before, "o alvo perdeu vida");
    h.succeed();
  }

  /** Os blocos e itens novos tem modelo do Blockbench (JSON com elementos) e continuam registrados. */
  @GameTest(template = "empty", batch = "geo_models_4")
  public static void blockAndItemModelsExist(GameTestHelper h) {
    for (String b : List.of("arcane_altar", "arcane_workbench", "rune_lamp", "mana_crystal", "hydra_seal")) {
      h.assertTrue(ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ArcaneMod.MODID, b)) != Blocks.AIR, "bloco registrado: " + b);
      h.assertTrue(modelHasElements("/assets/arcane/models/block/" + b + ".json"), "modelo do bloco " + b);
      h.assertTrue(hasResource("/assets/arcane/blockstates/" + b + ".json"), "blockstate " + b);
    }
    for (String i : List.of("arcane_pen", "creature_pen", "earth_pen", "food_pen", "metal_pen", "phoenix_pen", "potion_pen", "redstone_pen", "snow_pen",
        "stone_pen", "weapon_pen", "wood_pen", "blood_ink", "common_ink", "invisible_ink", "mixed_blood_ink", "mixed_common_ink", "mixed_invisible_ink", "permanent_ink")) {
      h.assertTrue(ForgeRegistries.ITEMS.getValue(new ResourceLocation(ArcaneMod.MODID, i)) != Items.AIR, "item registrado: " + i);
      h.assertTrue(modelHasElements("/assets/arcane/models/item/" + i + ".json"), "modelo do item " + i);
    }
    h.succeed();
  }

  /** Andar e rugir das Hidras do Blockbench vem da config central, dentro dos limites, e a conta do passo e continua e sem saltos. */
  @GameTest(template = "empty", batch = "geo_models_5")
  public static void hydraGaitComesFromCentralConfig(GameTestHelper h) {
    var p = com.arcane.entity.HydraGait.Params.fromConfig();
    h.assertTrue(p.swingDeg() >= 0 && p.swingDeg() <= 60 && p.liftDeg() >= 0 && p.liftDeg() <= 80, "balanco e dobra dentro dos limites");
    h.assertTrue(p.strideLegLengths() >= 0.3 && p.roarNeckDeg() >= 0 && p.roarNeckDeg() <= 90, "passo e rugido dentro dos limites");
    h.assertTrue(p.poseRate() > 0 && p.poseRate() <= 1, "taxa de transicao valida");
    double prev = com.arcane.entity.HydraGait.thigh(0, 0, 1, p);
    for (double c = 0.01; c <= 1.0001; c += 0.01) {
      double t = com.arcane.entity.HydraGait.thigh(0, c, 1, p);
      h.assertTrue(Math.abs(t - prev) < 0.12 * p.swingDeg(), "sem salto no passo (c=" + c + ")");
      prev = t;
    }
    h.assertTrue(com.arcane.entity.HydraGait.approach(0, 1, 1, p.poseRate()) < 1.0, "a transicao e gradual, nao um pulo");
    h.succeed();
  }

  private static boolean hasResource(String path) { return GeoAssets.exists(path); }

  private static boolean modelHasElements(String path) {
    try {
      return GeoAssets.json(path).has("elements");
    } catch (IOException e) {
      return false;
    }
  }
}
