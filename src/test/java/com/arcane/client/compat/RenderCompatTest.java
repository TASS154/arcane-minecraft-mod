package com.arcane.client.compat;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Deteccao de Embeddium/Rubidium e Oculus com predicados injetados (sem Forge) e reflexao que falha sem quebrar. */
class RenderCompatTest {

  @Test
  void noModsMeansNothingDetected() {
    var s = RenderCompat.detect(id -> false, () -> true);
    assertEquals(RenderCompat.State.NONE, s, "sem Oculus o pack nem e consultado: nada detectado");
  }

  @Test
  void embeddiumAndRubidiumBothCount() {
    assertTrue(RenderCompat.detect(Set.of("embeddium")::contains, () -> false).embeddium());
    assertTrue(RenderCompat.detect(Set.of("rubidium")::contains, () -> false).embeddium());
    assertFalse(RenderCompat.detect(Set.of("oculus")::contains, () -> false).embeddium());
  }

  @Test
  void packOnlyCountsWithOculusLoaded() {
    var withPack = RenderCompat.detect(Set.of("oculus")::contains, () -> true);
    assertTrue(withPack.oculus() && withPack.shaderPack());
    var noPack = RenderCompat.detect(Set.of("oculus")::contains, () -> false);
    assertTrue(noPack.oculus() && !noPack.shaderPack());
    var ghost = RenderCompat.detect(id -> false, () -> true);
    assertFalse(ghost.shaderPack(), "pack sem Oculus nao existe");
  }

  @Test
  void packProbeIsNotCalledWithoutOculus() {
    var calls = new AtomicInteger();
    RenderCompat.detect(id -> false, () -> { calls.incrementAndGet(); return true; });
    assertEquals(0, calls.get());
  }

  @Test
  void failingPredicatesNeverBreakDetection() {
    var s = RenderCompat.detect(id -> { throw new IllegalStateException("ModList nulo"); }, () -> { throw new NoClassDefFoundError("x"); });
    assertEquals(RenderCompat.State.NONE, s);
    var s2 = RenderCompat.detect(Set.of("oculus")::contains, () -> { throw new LinkageError("iris quebrado"); });
    assertTrue(s2.oculus());
    assertFalse(s2.shaderPack(), "erro na consulta do pack = sem pack");
  }

  @Test
  void postIsAllowedOnlyWithThePrefOnAndNoShaderPack() {
    var none = RenderCompat.State.NONE;
    var pack = new RenderCompat.State(false, true, true);
    var oculusNoPack = new RenderCompat.State(false, true, false);
    assertTrue(RenderCompat.postAllowed(true, none));
    assertFalse(RenderCompat.postAllowed(false, none), "opcao desligada");
    assertFalse(RenderCompat.postAllowed(true, pack), "shaderpack ativo desliga o post");
    assertTrue(RenderCompat.postAllowed(true, oculusNoPack), "Oculus sem pack nao atrapalha");
    assertTrue(RenderCompat.postAllowed(true, new RenderCompat.State(true, false, false)), "Embeddium nao muda o post");
  }

  @Test
  void cacheReevaluatesOnlyEveryIntervalTicks() {
    var pack = new AtomicBoolean(false);
    var calls = new AtomicInteger();
    var cache = new RenderCompat.Cache(Set.of("oculus")::contains, () -> { calls.incrementAndGet(); return pack.get(); }, RenderCompat.REEVALUATE_TICKS);
    assertEquals(1, calls.get(), "avalia na criacao");
    assertFalse(cache.state().shaderPack());
    pack.set(true);
    for (int i = 0; i < RenderCompat.REEVALUATE_TICKS - 1; i++) cache.tick();
    assertEquals(1, calls.get(), "dentro do intervalo usa o cache");
    assertFalse(cache.state().shaderPack());
    cache.tick();
    assertEquals(2, calls.get(), "no tick 40 reavalia");
    assertTrue(cache.state().shaderPack());
    pack.set(false);
    for (int i = 0; i < RenderCompat.REEVALUATE_TICKS; i++) cache.tick();
    assertFalse(cache.state().shaderPack(), "desligar o pack tambem e percebido");
  }

  // ---- reflexao ----

  /** Imita a API do Iris: getInstance() estatico e isShaderPackInUse(). */
  public static final class FakeIrisApi {
    public static boolean inUse = true;
    private static final FakeIrisApi INSTANCE = new FakeIrisApi();
    public static FakeIrisApi getInstance() { return INSTANCE; }
    public boolean isShaderPackInUse() { return inUse; }
  }

  /** Classe sem os metodos esperados. */
  public static final class WrongShape {}

  /** getInstance existe mas explode. */
  public static final class Exploding {
    public static Exploding getInstance() { throw new IllegalStateException("boom"); }
    public boolean isShaderPackInUse() { return true; }
  }

  @Test
  void reflectionReadsTheIrisApiWhenPresent() {
    FakeIrisApi.inUse = true;
    assertTrue(RenderCompat.irisPackInUse(name -> FakeIrisApi.class));
    FakeIrisApi.inUse = false;
    assertFalse(RenderCompat.irisPackInUse(name -> FakeIrisApi.class));
    FakeIrisApi.inUse = true;
  }

  @Test
  void reflectionAsksForTheRealIrisClassName() {
    var asked = new java.util.ArrayList<String>();
    RenderCompat.irisPackInUse(name -> { asked.add(name); return null; });
    assertEquals(java.util.List.of("net.irisshaders.iris.api.v0.IrisApi"), asked);
  }

  @Test
  void reflectionFailsQuietlyWhenTheClassIsMissingOrWrong() {
    assertFalse(RenderCompat.irisPackInUse(name -> null), "finder devolve nulo");
    assertFalse(RenderCompat.irisPackInUse(name -> { throw new NoClassDefFoundError(name); }), "classe ausente (Throwable)");
    assertFalse(RenderCompat.irisPackInUse(name -> WrongShape.class), "metodos ausentes");
    assertFalse(RenderCompat.irisPackInUse(name -> Exploding.class), "metodo que lanca");
  }

  @Test
  void reflectionWithTheRealClassLoaderFindsNoIrisInTheTestRuntime() {
    // Nenhum Iris no classpath de teste: Class.forName falha e o resultado e "sem pack".
    assertFalse(RenderCompat.irisPackInUse(name -> {
      try { return Class.forName(name); } catch (Throwable t) { return null; }
    }));
  }
}
