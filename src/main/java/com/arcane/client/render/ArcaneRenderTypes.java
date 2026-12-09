package com.arcane.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tipos de desenho proprios do mod. O jogo base nao tem um aditivo SEM teste de profundidade; o pulso de bordas precisa
 * dele para mostrar arestas atras da parede. A classe estende {@link RenderType} so para alcancar as pecas protegidas.
 */
@OnlyIn(Dist.CLIENT)
public final class ArcaneRenderTypes extends RenderType {
  private ArcaneRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling,
                            boolean sortOnUpload, Runnable setup, Runnable clear) {
    super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
    throw new UnsupportedOperationException("so serve para alcancar as pecas protegidas do RenderType");
  }

  /** Quads aditivos (SRC_ALPHA, ONE), cor por vertice, sem teste de profundidade, sem descarte de face e sem escrever profundidade. */
  public static final RenderType GLOW_NO_DEPTH = create("arcane_glow_no_depth", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
      1 << 16, false, false,
      CompositeState.builder()
          .setShaderState(POSITION_COLOR_SHADER)
          .setTransparencyState(LIGHTNING_TRANSPARENCY)
          .setDepthTestState(NO_DEPTH_TEST)
          .setCullState(NO_CULL)
          .setWriteMaskState(COLOR_WRITE)
          .createCompositeState(false));
}
