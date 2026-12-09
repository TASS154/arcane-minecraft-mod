package com.arcane.client.render.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Logica pura (sem classe do cliente) das placas do poste de treino: o nivel de armadura do boneco
 * ({@code ArcaneDummyEntity.armorTier()}: 0 nenhuma, 1 ferro, 2 diamante, 3 netherita) mostra placas CUMULATIVAS:
 * ferro = peito, diamante soma os ombros, netherita soma o elmo. Os numeros de cor sao PROVISORIOS
 * (docs/PERGUNTAS.md, "Revamp visual"); NAO visto em jogo.
 */
public final class TrainingPlates {
  private TrainingPlates() {}

  /** Placa e o nome do osso do modelo ({@code models/entity/training_post.json}). */
  public enum Plate {
    CHEST("plate_chest"), SHOULDERS("plate_shoulders"), HELM("plate_helm");

    private final String bone;

    Plate(String bone) { this.bone = bone; }

    public String bone() { return bone; }
  }

  /** Quantidade de niveis (nenhuma, ferro, diamante, netherita), igual a {@code ArcaneDummyEntity.ARMOR_NAMES}. */
  public static final int TIERS = 4;

  /** Cor (RGB) da placa por nivel; o nivel 0 nao tem placa (0 = sem tinta). Provisorio. */
  private static final int[] TINT = {0x000000, 0xD8D8D8, 0x6FE6DD, 0x4D4248};

  /** Nivel normalizado para 0..3 ({@code floorMod}, como o letreiro faz). */
  public static int normalize(int tier) { return Math.floorMod(tier, TIERS); }

  /** Placas visiveis no nivel (cumulativas). */
  public static Set<Plate> platesFor(int tier) {
    int t = normalize(tier);
    Set<Plate> out = EnumSet.noneOf(Plate.class);
    if (t >= 1) out.add(Plate.CHEST);
    if (t >= 2) out.add(Plate.SHOULDERS);
    if (t >= 3) out.add(Plate.HELM);
    return Collections.unmodifiableSet(out);
  }

  /** Cor RGB (0xRRGGBB) das placas do nivel; 0xFFFFFF (sem tinta) no nivel 0, onde nao ha placa. */
  public static int tintFor(int tier) {
    int t = normalize(tier);
    return t == 0 ? 0xFFFFFF : TINT[t];
  }

  /** Canal 0 (r), 1 (g) ou 2 (b) da cor do nivel, em 0..1. */
  public static float channel(int tier, int channel) {
    int rgb = tintFor(tier);
    int shift = 16 - 8 * channel;
    return ((rgb >> shift) & 0xFF) / 255f;
  }

  /** Inclinacao (graus, em Z) ao apanhar: 0 parado, sobe e desce com o tempo de dano. Provisorio. */
  public static final float HURT_WOBBLE_DEGREES = 8f;

  public static float hurtWobble(int hurtTime, int hurtDuration) {
    if (hurtTime <= 0 || hurtDuration <= 0) return 0f;
    float t = Math.min(1f, (float) hurtTime / hurtDuration);
    return (float) Math.sin(t * Math.PI) * HURT_WOBBLE_DEGREES;
  }
}
