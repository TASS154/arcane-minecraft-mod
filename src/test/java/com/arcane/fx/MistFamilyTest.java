package com.arcane.fx;

import com.arcane.execution.ElementVisuals;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Familia {@code mist} (Nuvem de Vapor): listada em FxFamilies (ModParticles registra um tipo por familia da lista), com 4 quadros macios e redondos, e fora do
 * conjunto dos sprites ja coloridos. Que {@link Fx#vapor} a usa (e nao a agua) e conferido no GameTest
 * {@code VaporGameTests.vaporParticlesUseTheMistFamilyNotWater}, porque precisa do registro de particulas do jogo.
 */
class MistFamilyTest {
  private static final Path ASSETS = Path.of("src/main/resources/assets/arcane");

  @Test
  void mistIsAnElementFamilyRegisteredLikeTheOthers() {
    assertEquals("mist", FxFamilies.MIST);
    assertTrue(FxFamilies.SPRITES.contains(FxFamilies.MIST));
    assertFalse(FxFamilies.PRECOLORED.contains(FxFamilies.MIST), "a nuvem leva a cor pedida (branco/cinza)");
  }

  @Test
  void noElementJsonPointsAtMistSoWaterKeepsItsDrops() {
    for (var e : com.arcane.execution.SpellElement.values()) {
      assertNotEquals(FxFamilies.MIST, ElementVisuals.load().get(e).sprite(), e + " nao usa a familia da nuvem");
    }
    assertEquals("water", ElementVisuals.load().get(com.arcane.execution.SpellElement.WATER).sprite());
  }

  @Test
  void particleJsonListsFourFramesThatExist() throws IOException {
    String json = Files.readString(ASSETS.resolve("particles/fx_mist.json"), StandardCharsets.UTF_8);
    for (int i = 0; i < 4; i++) {
      assertTrue(json.contains("\"arcane:fx_mist_" + i + "\""), "quadro " + i + " no json");
      assertTrue(Files.exists(ASSETS.resolve("textures/particle/fx_mist_" + i + ".png")), "png do quadro " + i);
    }
    assertFalse(json.contains("fx_mist_4"), "so 4 quadros");
  }

  @Test
  void framesAreSoftRoundAndDifferent() throws IOException {
    BufferedImage[] frames = new BufferedImage[4];
    for (int i = 0; i < 4; i++) {
      frames[i] = ImageIO.read(ASSETS.resolve("textures/particle/fx_mist_" + i + ".png").toFile());
      BufferedImage f = frames[i];
      int w = f.getWidth(), h = f.getHeight();
      assertEquals(w, h, "quadrado");
      assertEquals(0, alpha(f, 0, 0) + alpha(f, w - 1, 0) + alpha(f, 0, h - 1) + alpha(f, w - 1, h - 1), "cantos vazios (redondo)");
      for (int k = 0; k < w; k++) {
        assertEquals(0, alpha(f, k, 0) + alpha(f, k, h - 1) + alpha(f, 0, k) + alpha(f, w - 1, k), "borda do quadro vazia (sem corte seco)");
      }
      int center = alpha(f, w / 2, h / 2);
      assertTrue(center > 120 && center < 255, "centro translucido, nao solido: " + center);
      int maxStep = 0; // macio: nenhum degrau de alfa entre vizinhos acima de 25% da escala
      for (int y = 0; y < h; y++) for (int x = 1; x < w; x++) maxStep = Math.max(maxStep, Math.abs(alpha(f, x, y) - alpha(f, x - 1, y)));
      assertTrue(maxStep <= 64, "transicao suave, maior degrau " + maxStep);
      int sum = 0, lowest = 255;
      for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
        int rgb = f.getRGB(x, y);
        if (alpha(f, x, y) > 0) { lowest = Math.min(lowest, rgb & 255); sum++; }
      }
      assertTrue(sum > w * h / 4, "cobre boa parte do quadro");
      assertTrue(lowest >= 200, "branco/cinza claro (a cor e multiplicada no jogo)");
    }
    boolean differ = false;
    for (int y = 0; y < 32 && !differ; y++) for (int x = 0; x < 32; x++) if (frames[0].getRGB(x, y) != frames[3].getRGB(x, y)) { differ = true; break; }
    assertTrue(differ, "quadros diferentes entre si");
  }

  private static int alpha(BufferedImage f, int x, int y) { return f.getRGB(x, y) >>> 24; }
}
