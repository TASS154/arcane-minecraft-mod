package com.arcane;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * O fragmento de cristal tem textura propria de lasca (nao a do bloco): fundo transparente, 4 quadros como o bloco.
 * Gerada por {@code tools/gen_art_vfx.py} (crystal_fragment).
 */
class CrystalFragmentTextureTest {
  static final Path TEXTURES = Path.of("src/main/resources/assets/arcane/textures");
  static final Path FRAGMENT = TEXTURES.resolve("item/mana_crystal_fragment.png");
  static final Path BLOCK = TEXTURES.resolve("block/mana_crystal.png");

  static BufferedImage read(Path path) throws IOException {
    BufferedImage img = ImageIO.read(path.toFile());
    assertNotNull(img, "PNG ilegivel: " + path);
    return img;
  }

  @Test
  void fragmentIsNotTheBlockTexture() throws IOException {
    assertFalse(java.util.Arrays.equals(Files.readAllBytes(FRAGMENT), Files.readAllBytes(BLOCK)),
        "o fragmento nao pode ser byte a byte igual a textura do bloco");
    BufferedImage frag = read(FRAGMENT);
    BufferedImage block = read(BLOCK);
    boolean differs = frag.getWidth() != block.getWidth() || frag.getHeight() != block.getHeight();
    for (int y = 0; !differs && y < frag.getHeight(); y++) {
      for (int x = 0; x < frag.getWidth(); x++) {
        if (frag.getRGB(x, y) != block.getRGB(x, y)) {
          differs = true;
          break;
        }
      }
    }
    assertTrue(differs, "o fragmento nao pode ter os mesmos pixels do bloco");
  }

  @Test
  void hasTheFourFrameLayoutOfTheBlock() throws IOException {
    BufferedImage frag = read(FRAGMENT);
    BufferedImage block = read(BLOCK);
    assertEquals(16, frag.getWidth(), "largura do quadro");
    assertEquals(64, frag.getHeight(), "4 quadros 16x16 empilhados");
    assertEquals(block.getWidth(), frag.getWidth());
    assertEquals(block.getHeight(), frag.getHeight());
    assertTrue(Files.exists(Path.of(FRAGMENT + ".mcmeta")), "falta o .mcmeta da animacao");
    assertEquals(Files.readString(Path.of(BLOCK + ".mcmeta")).strip(),
        Files.readString(Path.of(FRAGMENT + ".mcmeta")).strip(), "o pulso deve ser o do bloco");
  }

  @Test
  void isMostlyTransparentShardInEveryFrame() throws IOException {
    BufferedImage frag = read(FRAGMENT);
    long transparent = 0;
    for (int frame = 0; frame < 4; frame++) {
      long frameTransparent = 0;
      for (int y = 0; y < 16; y++) {
        for (int x = 0; x < 16; x++) {
          if (((frag.getRGB(x, 16 * frame + y) >>> 24) & 0xFF) == 0) frameTransparent++;
        }
      }
      double pct = frameTransparent / 256.0;
      assertTrue(pct >= 0.30 && pct <= 0.70, "quadro " + frame + ": transparente " + pct + " fora de 30% a 70%");
      transparent += frameTransparent;
    }
    double total = transparent / 1024.0;
    assertTrue(total >= 0.30 && total <= 0.70, "transparente " + total + " fora de 30% a 70%");
  }
}
