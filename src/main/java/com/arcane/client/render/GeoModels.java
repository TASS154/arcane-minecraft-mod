package com.arcane.client.render;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Tabela central dos modelos de criatura vindos do Blockbench: camada, textura e os numeros de apresentacao (escala
 * visual e sombra), num lugar so. A escala de cada Hidra vem da geometria (ver {@link #HYDRA_BODY_REF_BLOCKS}).
 * Os arquivos entram por {@code tools/import_blockbench.py}.
 */
public final class GeoModels {
  private GeoModels() {}

  public record Def(String name, float scale, float shadow) {}

  /** Escalas visuais (o export tem o tamanho "de modelagem"; as hitboxes nao mudam). */
  public static final Def RUIN_GUARDIAN = new Def("ruin_guardian", 0.75f, 1.1f);
  public static final Def CRYSTAL_SENTINEL = new Def("crystal_sentinel", 0.7f, 0.9f);
  public static final Def STONE_CRAWLER = new Def("stone_crawler", 0.6f, 0.9f);
  public static final Def SPECTRAL_WOLF = new Def("spectral_wolf", 0.5f, 0.5f);
  public static final Def ARCANE_GOLEM = new Def("arcane_golem", 0.8f, 0.9f);

  /** Altura do topo do tronco da Hidra procedural (blocos, por escala do estagio): o modelo novo e dimensionado para igualar. */
  public static final float HYDRA_BODY_REF_BLOCKS = 2.3f;

  /** Os modelos que nao sao Hidra. */
  public static final List<Def> CREATURES = List.of(RUIN_GUARDIAN, CRYSTAL_SENTINEL, STONE_CRAWLER, SPECTRAL_WOLF, ARCANE_GOLEM);

  public static ModelLayerLocation layer(String name) { return new ModelLayerLocation(new ResourceLocation("arcane", name), "geo"); }

  public static ResourceLocation texture(String name) { return new ResourceLocation("arcane", "textures/entity/geo/" + name + ".png"); }

  /** Camadas luminosas existentes do modelo (<nome>_glow.png e <nome>_glow2.png), na ordem. */
  public static List<ResourceLocation> glows(String name) {
    List<ResourceLocation> out = new ArrayList<>();
    for (String suffix : new String[] {"_glow", "_glow2"}) {
      ResourceLocation r = new ResourceLocation("arcane", "textures/entity/geo/" + name + suffix + ".png");
      if (net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(r).isPresent()) out.add(r);
    }
    return out;
  }

  /** Todos os nomes de modelo (criaturas e Hidras) cuja camada precisa ser registrada. */
  public static List<String> allNames() {
    List<String> all = new ArrayList<>();
    for (Def d : CREATURES) all.add(d.name());
    all.addAll(com.arcane.entity.HydraLooks.allModelNames());
    return all;
  }
}
