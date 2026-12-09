package com.arcane.entity;

/**
 * Passo e poses da Hidra dos modelos do Blockbench (logica pura, sem classes de cliente, para o renderer e para os testes).
 * O export so tem idle, attack, stunned e death; o andar e o rugir sao PROPRIOS e procedurais: aqui sai a conta, o renderer
 * aplica nas bones. Angulos em graus no sinal do Java (xRot negativo = a parte da frente sobe; numa perna pendurada,
 * xRot negativo leva o pe para a frente).
 *
 * <p>Andar: passo em diagonal (pata 0 com a 3, 1 com a 2: 0 e 1 da frente, 2 e 3 de tras). O ciclo avanca com a distancia andada
 * (passo mais curto em Hidra pequena, mais longo em grande), nao com o tempo, entao o pe nao patina. Na fase de levar o pe
 * para a frente o joelho dobra (a pata sobe) e na fase de apoio ela empurra para tras. Transicoes (andar, rugir, morder) sao
 * suaves ({@link #approach}), nunca um salto.
 */
public final class HydraGait {
  private HydraGait() {}

  public static final int LEGS = 4;
  /** Fase de cada pata no ciclo (0 e 3 juntas, 1 e 2 juntas, em oposicao). */
  public static final double[] LEG_PHASE = {0.0, 0.5, 0.5, 0.0};
  /** Fracao do ciclo em que o pe esta no ar (o resto e apoio). */
  public static final double SWING_FRACTION = 0.5;
  /** Corpo: subida e descida (px) duas vezes por ciclo, balanco lateral do peito (graus) e balanco de cada gomo da cauda (graus). */
  public static final double BODY_BOB_PX = 1.4, BODY_ROLL_DEG = 1.8, TAIL_SWAY_DEG = 2.2;
  /** Boca aberta (radianos) ao morder, rugir e soprar. */
  public static final double JAW_BITE_RAD = 0.9, JAW_ROAR_RAD = 0.95, JAW_BREATH_RAD = 0.75;
  /** Rugir: a cabeca se ergue (graus, alem do pescoco) e o quanto o sopro ergue (fracao do rugido). */
  public static final double ROAR_HEAD_DEG = 28, BREATH_RAISE = 0.5;

  /** Parametros da config central ({@code ArcaneConfig.HYDRA_WALK_*}, {@code HYDRA_ROAR_LIFT}, {@code HYDRA_POSE_RATE}). */
  public record Params(double swingDeg, double liftDeg, double strideLegLengths, double roarNeckDeg, double poseRate) {
    public static final Params DEFAULT = new Params(24.0, 32.0, 1.3, 40.0, 0.18);

    /** Le a config central; se ela ainda nao carregou (ou num servidor remoto, onde o cliente nao a recebe), usa o padrao. */
    public static Params fromConfig() {
      try {
        return new Params(com.arcane.config.ArcaneConfig.HYDRA_WALK_SWING.get(), com.arcane.config.ArcaneConfig.HYDRA_WALK_LIFT.get(),
            com.arcane.config.ArcaneConfig.HYDRA_WALK_STRIDE.get(), com.arcane.config.ArcaneConfig.HYDRA_ROAR_LIFT.get(),
            com.arcane.config.ArcaneConfig.HYDRA_POSE_RATE.get());
      } catch (IllegalStateException | NullPointerException e) {
        return DEFAULT;
      }
    }
  }

  /** Posicao no ciclo (0 a 1) de uma pata. */
  public static double legCycle(int leg, double cycle) {
    double c = (cycle + LEG_PHASE[leg]) % 1.0;
    return c < 0 ? c + 1.0 : c;
  }

  /** Coxa: xRot em graus (negativo = pe para a frente). No inicio do ciclo o pe esta mais a frente e depois recua no apoio. */
  public static double thigh(int leg, double cycle, double amp, Params p) {
    return -p.swingDeg() * amp * Math.cos(2 * Math.PI * legCycle(leg, cycle));
  }

  /** Dobra do joelho (graus, sempre {@code >= 0}; o renderer aplica no sentido de dobra de cada joelho): so no ar, em arco suave. */
  public static double lift(int leg, double cycle, double amp, Params p) {
    double c = legCycle(leg, cycle);
    double start = 1.0 - SWING_FRACTION;
    if (c < start) return 0;
    return p.liftDeg() * amp * Math.sin(Math.PI * (c - start) / SWING_FRACTION);
  }

  /** Quanto do ciclo anda uma distancia (blocos) dado o tamanho do passo (blocos por ciclo). */
  public static double cycleAdvance(double blocks, double strideBlocks) {
    return strideBlocks <= 1e-6 ? 0 : blocks / strideBlocks;
  }

  /** Aproxima {@code current} de {@code target} em {@code ticks} ticks, fechando a fracao {@code rate} da distancia a cada tick (sem passar do alvo). */
  public static double approach(double current, double target, double ticks, double rate) {
    if (ticks <= 0) return current;
    double keep = Math.pow(1.0 - Math.min(1.0, Math.max(0.0, rate)), ticks);
    return target + (current - target) * keep;
  }

  /** Quanto o corpo anda: 0 parado, 1 andando; ate {@code full} blocos por tick. */
  public static double walkAmount(double blocksPerTick, double full) {
    return full <= 1e-6 ? 0 : Math.min(1.0, Math.max(0.0, blocksPerTick / full));
  }
}
