package com.arcane.client.post;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * {@link PostChain} proprio do mod. O {@code PostChain} do 1.20.1 nao tem {@code setUniform} e guarda os passes em lista
 * privada; como o construtor da superclasse chama {@link #addPass} (publico) para cada passe do JSON, esta subclasse so
 * guarda o {@link PostPass} devolvido e depois ajusta uniforms escalares pelo {@code EffectInstance} publico do passe. Sem
 * access transformer, sem reflexao.
 */
final class ArcanePostChain extends PostChain {
  /**
   * SEM inicializador de proposito: {@link #addPass} roda dentro do construtor da superclasse, e um inicializador de campo
   * aqui apagaria o que ela ja guardou.
   */
  private List<PostPass> captured;

  ArcanePostChain(TextureManager textures, ResourceManager resources, RenderTarget screen, ResourceLocation location) throws IOException {
    super(textures, resources, screen, location);
  }

  @Override
  public PostPass addPass(String name, RenderTarget in, RenderTarget out) throws IOException {
    PostPass pass = super.addPass(name, in, out);
    if (captured == null) captured = new ArrayList<>();
    captured.add(pass);
    return pass;
  }

  /** Quantos passes o JSON criou (diagnostico). */
  int passCount() { return captured == null ? 0 : captured.size(); }

  /** Ajusta o uniform escalar em todo passe que o declara; devolve se algum o tinha. */
  boolean setUniform(String name, float value) {
    boolean found = false;
    if (captured != null) {
      for (PostPass pass : captured) {
        Uniform u = pass.getEffect().getUniform(name);
        if (u != null) {
          u.set(value);
          found = true;
        }
      }
    }
    return found;
  }
}
