package com.arcane.client;

import com.arcane.ArcaneMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Diretor da cutscene dos glifos originais (revamp visual, F7), so no cliente do CONJURADOR: o servidor manda o inicio
 * ({@code S2CCutscenePacket}, so a ele e so com a regra de mundo {@code cutscenes} ligada) e este diretor aplica o
 * enquadramento por quadros-chave ({@link CutsceneTrack}): faixas pretas, campo de visao, mao e HUD escondidos e, no inicio,
 * um clarao curto (cortado com "reduzir clarões").
 *
 * <p>Dura no maximo 2,5 s e nunca trava a entrada: qualquer tecla de movimento apertada depois do inicio, dano, abrir uma tela
 * ou a opcao {@code cutscenes} desligada a cancelam na hora. Nao move a posicao da camera (isso pede access transformer e esta
 * pendente: docs/PERGUNTAS.md, pergunta aberta (a)). Nada vai ao servidor. NAO visto em jogo.
 */
@Mod.EventBusSubscriber(modid = ArcaneMod.MODID, value = Dist.CLIENT)
public final class CutsceneDirector {
  private CutsceneDirector() {}

  /** Id da camada que desenha as faixas e o clarao (registrada em {@code ClientSetup}); as outras camadas somem na cutscene. */
  public static final ResourceLocation OVERLAY_ID = new ResourceLocation(ArcaneMod.MODID, "cutscene");
  public static final String OVERLAY_NAME = "cutscene";

  private static boolean active;
  private static ResourceLocation glyph;
  private static int total;
  private static int age;
  private static int heldKeys;
  private static float lastHealth;

  /** A cutscene esta rodando? */
  public static boolean isActive() { return active; }

  /** Glifo da cutscene em curso (nulo se nao ha). */
  public static ResourceLocation glyph() { return active ? glyph : null; }

  /** Tick da cutscene em curso (so para testes e diagnostico). */
  public static int age() { return age; }

  /** O servidor mandou comecar. Ignora se a opcao esta desligada, se ja ha uma em curso ou se o jogador e espectador. */
  public static void start(ResourceLocation glyphId, int ticks) {
    Minecraft mc = Minecraft.getInstance();
    LocalPlayer player = mc.player;
    if (player == null || active || player.isSpectator() || !ClientPrefs.cutscenes()) return;
    glyph = glyphId;
    total = CutsceneTrack.clampTicks(ticks, com.arcane.network.packet.S2CCutscenePacket.MAX_TICKS);
    age = 0;
    heldKeys = keyMask(mc);
    lastHealth = life(player);
    active = true;
  }

  /** Para na hora (cancelamento, fim ou saida do mundo). */
  public static void stop() {
    active = false;
    glyph = null;
    age = 0;
  }

  /** O que a cutscene pede neste instante; so faz sentido com {@link #isActive()}. */
  static CutsceneTrack.Sample sample(float partial) {
    return CutsceneTrack.sampleDefault(CutsceneTrack.progress(age, partial, total), ClientPrefs.reduceFlashes());
  }

  private static float life(LocalPlayer p) { return p.getHealth() + p.getAbsorptionAmount(); }

  /** Bits: frente, tras, esquerda, direita, pulo, agachar, correr. */
  private static int keyMask(Minecraft mc) {
    var o = mc.options;
    int m = 0;
    if (o.keyUp.isDown()) m |= 1;
    if (o.keyDown.isDown()) m |= 1 << 1;
    if (o.keyLeft.isDown()) m |= 1 << 2;
    if (o.keyRight.isDown()) m |= 1 << 3;
    if (o.keyJump.isDown()) m |= 1 << 4;
    if (o.keyShift.isDown()) m |= 1 << 5;
    if (o.keySprint.isDown()) m |= 1 << 6;
    return m;
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END || !active) return;
    Minecraft mc = Minecraft.getInstance();
    LocalPlayer player = mc.player;
    if (player == null || mc.level == null || !ClientPrefs.cutscenes() || player.isSpectator()) {
      stop();
      return;
    }
    if (mc.isPaused()) return; // pausa de mundo local: o relogio da cutscene para junto
    int now = keyMask(mc);
    float life = life(player);
    boolean cancel = mc.screen != null || CutsceneTrack.newKeyPressed(now, heldKeys) || CutsceneTrack.tookDamage(lastHealth, life);
    heldKeys = CutsceneTrack.stillHeld(now, heldKeys);
    lastHealth = life;
    if (cancel || ++age >= total) stop();
  }

  @SubscribeEvent
  public static void fov(ViewportEvent.ComputeFov event) {
    if (!active) return;
    event.setFOV(event.getFOV() * sample((float) event.getPartialTick()).fov());
  }

  @SubscribeEvent
  public static void hand(RenderHandEvent event) {
    if (active) event.setCanceled(true);
  }

  /** HUD escondida: toda camada some, menos a da propria cutscene. */
  @SubscribeEvent
  public static void hud(RenderGuiOverlayEvent.Pre event) {
    if (active && !OVERLAY_ID.equals(event.getOverlay().id())) event.setCanceled(true);
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
    stop();
  }

  /** Camada acima de todas: faixas pretas em cima e embaixo, mais o clarao de entrada. */
  public static final class Overlay implements IGuiOverlay {
    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
      if (!active) return;
      CutsceneTrack.Sample s = sample(partialTick);
      int bar = Math.round(height * CutsceneTrack.BAR_HEIGHT_FRACTION * s.bars());
      if (bar > 0) {
        g.fill(0, 0, width, bar, 0xFF000000);
        g.fill(0, height - bar, width, height, 0xFF000000);
      }
      int flash = Math.round(255f * CutsceneTrack.FLASH_ALPHA * s.flash());
      if (flash > 0) g.fill(0, 0, width, height, (flash << 24) | 0xE8E0FF);
    }
  }
}
