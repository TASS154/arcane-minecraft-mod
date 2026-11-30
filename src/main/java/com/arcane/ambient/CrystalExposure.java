package com.arcane.ambient;

/**
 * Regras puras dos fragmentos de cristal de mana (QA rodada 5, item 5). Sem classes do Minecraft, para o JUnit cobrir.
 *
 * <p>O contador de exposicao e em segundos. Sobe 1 s por segundo enquanto o jogador tem um fragmento perto ou no
 * inventario; sem fragmento, desce {@code fallRate} vezes mais rapido. Nao zera sozinho: largar o fragmento ou se
 * afastar so faz ele descer no ritmo de descida.
 */
public final class CrystalExposure {
  /** Zona maxima de envenenamento (a mesma da tabela de zonas do cristal). */
  public static final int MAX_ZONE = 5;

  private CrystalExposure() {}

  /** Avanca o contador um passo: sobe no ritmo normal se exposto, senao desce fallRate vezes mais rapido. Nunca negativo. */
  public static double step(double seconds, boolean exposed, double dtSeconds, double fallRate) {
    double next = exposed ? seconds + dtSeconds : seconds - dtSeconds * fallRate;
    return Math.max(0.0, next);
  }

  /** Fraqueza I comeca quando o contador chega ao limiar. */
  public static boolean weaknessDue(double seconds, int weaknessSeconds) {
    return seconds >= weaknessSeconds;
  }

  /**
   * Zona de envenenamento pelo contador: 0 antes do limiar; zona 1 no limiar; sobe uma zona a cada passo de
   * {@code zoneStepSeconds}, ate {@link #MAX_ZONE}.
   */
  public static int poisonZone(double seconds, int poisonSeconds, int zoneStepSeconds) {
    if (seconds < poisonSeconds) return 0;
    int zone = 1 + (int) ((seconds - poisonSeconds) / Math.max(1, zoneStepSeconds));
    return Math.min(MAX_ZONE, zone);
  }

  /**
   * Taxa de envenenamento na mesma escala de {@code ManaPoisoningService}: a zona 1 so causa confusao (taxa 0,2, que nao
   * passa do limite de dano); cada zona acima soma 0,1.
   */
  public static double poisonRate(int zone) {
    return zone <= 0 ? 0.0 : 0.2 + 0.1 * (zone - 1);
  }

  /** Multiplicador de regeneracao e poder do fragmento: 2 no inventario, 1,5 perto, 1 sem fragmento (valores em config). */
  public static double boost(boolean carried, boolean near, double carryMultiplier, double nearMultiplier) {
    if (carried) return carryMultiplier;
    if (near) return nearMultiplier;
    return 1.0;
  }

  /** Sorteio do fragmento ao quebrar um cristal sem Toque de Seda. {@code roll} vem de [0, 1). */
  public static boolean dropsFragment(double roll, double chance) {
    return roll < chance;
  }
}
