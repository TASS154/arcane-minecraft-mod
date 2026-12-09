package com.arcane.client;

import java.util.List;

/**
 * Quadros-chave da cutscene dos glifos originais, em funcao pura (sem nada do jogo, para testar em JUnit). Cada quadro-chave
 * diz, num ponto do progresso (0 a 1, do primeiro ao ultimo tick), quanto das faixas pretas esta aberto, a escala do campo de
 * visao e a forca do clarao; entre dois quadros a curva e suave ({@link #smooth}). O {@link CutsceneDirector} so aplica o que
 * sai daqui.
 *
 * <p>Numeros provisorios de aparencia (docs/PERGUNTAS.md, "Revamp visual"): NAO vistos em jogo.
 */
public final class CutsceneTrack {
  private CutsceneTrack() {}

  /** Quadro-chave: {@code at} (0 a 1), faixas (0 fechadas a 1 abertas por inteiro), escala do FOV e clarao (0 a 1). */
  public record Key(float at, float bars, float fov, float flash) {}

  /** O que a cutscene pede num instante. */
  public record Sample(float bars, float fov, float flash) {
    /** Sem clarao (opcao "reduzir clarões"): o resto fica igual. */
    public Sample withoutFlash() { return new Sample(bars, fov, 0f); }
  }

  /** Altura de cada faixa preta com {@code bars = 1}, como fracao da altura da tela (cinemascope, provisorio). */
  public static final float BAR_HEIGHT_FRACTION = 0.12f;
  /** Intensidade maxima do clarao (alfa de 0 a 1 da tela inteira). */
  public static final float FLASH_ALPHA = 0.45f;
  /** Escala minima e maxima do campo de visao aceita do quadro-chave (um quadro absurdo nao deforma a tela). */
  public static final float FOV_MIN_SCALE = 0.5f, FOV_MAX_SCALE = 1.5f;

  /**
   * Faixas entram em ~12% da cena, o FOV fecha um pouco (tensao) com um clarao curto na entrada, segura, abre alem do normal
   * no desfecho e as faixas saem nos ultimos 15%. Os quadros precisam estar em ordem crescente de {@code at}.
   */
  public static final List<Key> DEFAULT = List.of(
      new Key(0.00f, 0.0f, 1.00f, 0.0f),
      new Key(0.12f, 1.0f, 0.90f, 1.0f),
      new Key(0.22f, 1.0f, 0.88f, 0.0f),
      new Key(0.70f, 1.0f, 0.93f, 0.0f),
      new Key(0.85f, 1.0f, 1.08f, 0.0f),
      new Key(1.00f, 0.0f, 1.00f, 0.0f));

  /** Duracao aceita (ticks): de 1 ate o teto da cutscene (2,5 s). */
  public static int clampTicks(int ticks, int max) {
    return Math.max(1, Math.min(Math.max(1, max), ticks));
  }

  /** Progresso (0 a 1) no tick {@code age} mais a fracao do tick ({@code partial}), numa cutscene de {@code total} ticks. */
  public static float progress(float age, float partial, int total) {
    if (total <= 0) return 1f;
    return clamp01((age + partial) / total);
  }

  /** Curva suave (3t^2 - 2t^3) entre 0 e 1. */
  public static float smooth(float t) {
    float c = clamp01(t);
    return c * c * (3f - 2f * c);
  }

  /** A mesma curva no intervalo de dois quadros: o valor em {@code t} (0 a 1) entre {@code a} e {@code b}. */
  public static float lerp(float a, float b, float t) {
    return a + (b - a) * smooth(t);
  }

  /**
   * Valor da trilha no {@code progress} dado. Antes do primeiro quadro vale o primeiro; depois do ultimo, o ultimo; entre dois,
   * a interpolacao suave. Lista vazia devolve "sem cutscene" (faixas fechadas, FOV normal, sem clarao).
   */
  public static Sample sample(List<Key> keys, float progress) {
    if (keys.isEmpty()) return new Sample(0f, 1f, 0f);
    float p = clamp01(progress);
    Key first = keys.get(0);
    if (p <= first.at()) return of(first);
    for (int i = 1; i < keys.size(); i++) {
      Key a = keys.get(i - 1), b = keys.get(i);
      if (p <= b.at()) {
        float span = b.at() - a.at();
        float t = span <= 1e-6f ? 1f : (p - a.at()) / span;
        return new Sample(clamp01(lerp(a.bars(), b.bars(), t)), clampFov(lerp(a.fov(), b.fov(), t)), clamp01(lerp(a.flash(), b.flash(), t)));
      }
    }
    return of(keys.get(keys.size() - 1));
  }

  /** Atalho da trilha padrao, com o clarao cortado quando "reduzir clarões" esta ligado. */
  public static Sample sampleDefault(float progress, boolean reduceFlashes) {
    Sample s = sample(DEFAULT, progress);
    return reduceFlashes ? s.withoutFlash() : s;
  }

  private static Sample of(Key k) {
    return new Sample(clamp01(k.bars()), clampFov(k.fov()), clamp01(k.flash()));
  }

  private static float clampFov(float v) { return v < FOV_MIN_SCALE ? FOV_MIN_SCALE : Math.min(v, FOV_MAX_SCALE); }

  private static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }

  /**
   * A cutscene cancela por tecla de movimento APERTA DE NOVO depois do inicio: {@code now} e {@code atStart} sao mascaras de
   * bits das teclas (frente, tras, esquerda, direita, pulo, agachar, correr). Quem ja vinha andando nao cancela sem querer ao
   * conjurar; soltar e apertar outra vez (ou apertar outra tecla) cancela.
   */
  public static boolean newKeyPressed(int now, int atStart) {
    return (now & ~atStart) != 0;
  }

  /** Teclas que continuam apertadas desde o inicio: soltou, sai da mascara (apertar de novo passa a cancelar). */
  public static int stillHeld(int now, int held) {
    return now & held;
  }

  /**
   * Pontos de vida (mais absorcao) cairam desde o ultimo tick? Dano cancela a cutscene; curar nao.
   */
  public static boolean tookDamage(float last, float now) {
    return now < last - 1e-3f;
  }
}
