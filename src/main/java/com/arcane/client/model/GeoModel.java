package com.arcane.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Modelo de entidade vindo de um export Bedrock do Blockbench, com as animacoes PROPRIAS dele (nao as do vanilla). Cada
 * quadro, o {@link Animator} da entidade escolhe quais clipes tocam (e com que peso), e este modelo mistura os clipes e
 * soma o resultado ao pose de repouso das bones.
 */
public class GeoModel<T extends Entity> extends HierarchicalModel<T> {
  /** Escolhe os clipes de cada quadro: chama {@link GeoModel#play} e, se quiser, {@link GeoModel#rot}. */
  @FunctionalInterface
  public interface Animator<T extends Entity> {
    void animate(GeoModel<T> m, T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch);
  }

  private record Play(BedrockAnim.Clip clip, float seconds, float weight) {}

  public final String name;
  private final ModelPart root;
  private final Map<String, ModelPart> bones;
  private final Map<String, BedrockAnim.Clip> clips;
  private final Animator<T> animator;
  private final List<Play> plays = new ArrayList<>();
  private final float[] rot = new float[3], pos = new float[3], scl = new float[3];

  public GeoModel(String name, ModelPart root, Animator<T> animator) {
    this.name = name;
    this.root = root;
    this.bones = BedrockGeo.index(name, root);
    this.clips = BedrockAnim.clips(name);
    this.animator = animator;
  }

  @Override
  public ModelPart root() { return root; }

  public ModelPart bone(String bone) { return bones.get(bone); }

  public Map<String, ModelPart> bones() { return bones; }

  public boolean has(String clip) { return clips.containsKey(clip); }

  /** Duracao do clipe em segundos (0 se ele nao existe). */
  public float length(String clip) {
    var c = clips.get(clip);
    return c == null ? 0 : c.length();
  }

  /** Toca o clipe no instante {@code seconds} (tempo corrido; ele repete ou trava no fim, conforme o export) com um peso. */
  public void play(String clip, float seconds, float weight) {
    var c = clips.get(clip);
    if (c != null && weight > 0f) plays.add(new Play(c, c.local(seconds), weight));
  }

  /** Soma uma rotacao (radianos, convencao do Java) a uma bone: olhar, mirar etc. */
  public void rot(String bone, float x, float y, float z) {
    ModelPart p = bones.get(bone);
    if (p == null) return;
    p.xRot += x;
    p.yRot += y;
    p.zRot += z;
  }

  @Override
  public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
    root.getAllParts().forEach(p -> { p.resetPose(); p.xScale = 1f; p.yScale = 1f; p.zScale = 1f; p.visible = true; });
    plays.clear();
    animator.animate(this, entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
    mix();
  }

  /** Mistura os clipes escolhidos (pesos normalizados) e aplica em cada bone: rotacao e posicao somam, escala multiplica. */
  private void mix() {
    if (plays.isEmpty()) return;
    float total = 0;
    for (Play p : plays) total += p.weight();
    Set<String> names = new HashSet<>();
    for (Play p : plays) names.addAll(p.clip().bones().keySet());
    for (String bone : names) {
      ModelPart part = bones.get(bone);
      if (part == null) continue;
      float rx = 0, ry = 0, rz = 0, px = 0, py = 0, pz = 0, sx = 0, sy = 0, sz = 0;
      for (Play p : plays) {
        float w = p.weight() / total;
        var bt = p.clip().bones().get(bone);
        float t = p.seconds();
        if (bt != null && bt.rot() != null) { bt.rot().sample(t, rot); rx += rot[0] * w; ry += rot[1] * w; rz += rot[2] * w; }
        if (bt != null && bt.pos() != null) { bt.pos().sample(t, pos); px += pos[0] * w; py += pos[1] * w; pz += pos[2] * w; }
        if (bt != null && bt.scale() != null) { bt.scale().sample(t, scl); sx += scl[0] * w; sy += scl[1] * w; sz += scl[2] * w; }
        else { sx += w; sy += w; sz += w; }
      }
      part.xRot += (float) -Math.toRadians(rx);
      part.yRot += (float) Math.toRadians(ry);
      part.zRot += (float) -Math.toRadians(rz);
      part.x += px;
      part.y += -py;
      part.z += pz;
      part.xScale *= sx;
      part.yScale *= sy;
      part.zScale *= sz;
    }
  }
}
