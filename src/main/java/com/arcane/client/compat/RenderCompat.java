package com.arcane.client.compat;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Compatibilidade com Embeddium/Rubidium e Oculus, SEM import e SEM dependencia de build: so {@code ModList} e reflexao em
 * {@code net.irisshaders.iris.api.v0.IrisApi}. Decisao 24 (docs/DECISIONS.md): Embeddium so e detectado e registrado no log;
 * Oculus com shaderpack ativo desliga o post proprio (cada efeito cai para geometria).
 * <p>
 * A deteccao e pura: recebe um predicado de "mod carregado" e um de "pack em uso", para o JUnit nao depender do Forge.
 * O estado vivo ({@link #state()}) e reavaliado a cada {@link #REEVALUATE_TICKS} ticks, porque o jogador pode ligar ou
 * desligar o pack no meio da sessao.
 */
public final class RenderCompat {
  private static final Logger LOGGER = LogUtils.getLogger();

  /** Intervalo da reavaliacao do pack em uso (ticks de cliente). */
  public static final int REEVALUATE_TICKS = 40;
  public static final String IRIS_API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";

  /** Resultado da deteccao. {@code shaderPack} so pode ser verdadeiro com {@code oculus}. */
  public record State(boolean embeddium, boolean oculus, boolean shaderPack) {
    public static final State NONE = new State(false, false, false);
  }

  /** Cache reavaliado a cada N ticks; instanciavel com predicados falsos para teste. */
  public static final class Cache {
    private final Predicate<String> modLoaded;
    private final BooleanSupplier packInUse;
    private final int interval;
    private State state = State.NONE;
    private int ticks;

    public Cache(Predicate<String> modLoaded, BooleanSupplier packInUse, int interval) {
      this.modLoaded = modLoaded;
      this.packInUse = packInUse;
      this.interval = Math.max(1, interval);
      refresh();
    }

    /** Avalia na hora e zera a contagem. */
    public State refresh() {
      ticks = 0;
      state = detect(modLoaded, packInUse);
      return state;
    }

    /** Chamar uma vez por tick de cliente; reavalia a cada {@code interval} chamadas. */
    public void tick() {
      if (++ticks >= interval) refresh();
    }

    public State state() { return state; }
  }

  /**
   * Deteccao pura. O predicado de pack so e consultado com o Oculus carregado, e qualquer falha dele conta como "sem pack"
   * (nunca derruba o cliente).
   */
  public static State detect(Predicate<String> modLoaded, BooleanSupplier packInUse) {
    boolean embeddium = safe(() -> modLoaded.test("embeddium") || modLoaded.test("rubidium"));
    boolean oculus = safe(() -> modLoaded.test("oculus"));
    boolean pack = oculus && safe(packInUse);
    return new State(embeddium, oculus, pack);
  }

  /**
   * O post proprio so roda com a opcao ligada e sem shaderpack ativo (o framebuffer e a profundidade passam a ser do pack).
   * Funcao pura para teste.
   */
  public static boolean postAllowed(boolean postEffectsPref, State state) {
    return postEffectsPref && !state.shaderPack();
  }

  /**
   * Pergunta ao Iris/Oculus, por reflexao, se um shaderpack esta em uso. Classe ausente, metodo diferente ou qualquer erro
   * (Throwable) = {@code false}.
   */
  public static boolean irisPackInUse(Function<String, Class<?>> classFinder) {
    try {
      Class<?> api = classFinder.apply(IRIS_API_CLASS);
      if (api == null) return false;
      Object instance = api.getMethod("getInstance").invoke(null);
      Object result = api.getMethod("isShaderPackInUse").invoke(instance);
      return result instanceof Boolean b && b;
    } catch (Throwable t) {
      return false;
    }
  }

  private static boolean safe(BooleanSupplier s) {
    try {
      return s.getAsBoolean();
    } catch (Throwable t) {
      return false;
    }
  }

  // ---- estado vivo (so cliente) ----

  private static Cache live;

  private static Class<?> forName(String name) {
    try {
      return Class.forName(name);
    } catch (Throwable t) {
      return null;
    }
  }

  private static synchronized Cache live() {
    if (live == null) {
      live = new Cache(id -> net.minecraftforge.fml.ModList.get() != null && net.minecraftforge.fml.ModList.get().isLoaded(id),
          () -> irisPackInUse(RenderCompat::forName), REEVALUATE_TICKS);
    }
    return live;
  }

  /** Detecta e registra no log (chamar uma vez no setup do cliente). */
  public static void init() {
    State s = live().refresh();
    LOGGER.info("Arcane render compat: Embeddium/Rubidium={}, Oculus={}, shaderpack ativo={}", s.embeddium(), s.oculus(), s.shaderPack());
  }

  /** Um tick de cliente: reavalia o pack a cada 40 ticks e avisa no log quando ele muda. */
  public static void tick() {
    Cache c = live();
    boolean before = c.state().shaderPack();
    c.tick();
    if (before != c.state().shaderPack()) {
      LOGGER.info("Arcane render compat: shaderpack {} (post proprio {})", c.state().shaderPack() ? "ligado" : "desligado",
          c.state().shaderPack() ? "desligado" : "liberado");
    }
  }

  public static State state() { return live().state(); }

  /** O post proprio pode rodar agora? (opcao do jogador e sem shaderpack ativo). */
  public static boolean postAllowed() {
    return postAllowed(com.arcane.client.ClientPrefs.postEffects(), state());
  }

  private RenderCompat() {}
}
