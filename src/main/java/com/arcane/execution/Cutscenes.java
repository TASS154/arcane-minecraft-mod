package com.arcane.execution;

import com.arcane.config.WorldRules;
import com.arcane.glyph.GlyphDefinition;
import com.arcane.glyph.GlyphRegistry;
import com.arcane.network.ModNetwork;
import com.arcane.network.packet.S2CCutscenePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.Set;
import java.util.TreeSet;

/**
 * Cutscene dos glifos originais (revamp visual, F7; decisao 24 item 7 em docs/DECISIONS.md). So o CONJURADOR recebe, so para
 * glifos da familia {@value #FAMILY} (os 7 de tier 5 guardados pelas Hidras) e so com a regra de mundo {@value #RULE} ligada.
 * A lista elegivel sai do registro de glifos (campo {@code families} dos JSON gerados por {@code tools/glyph_table.py}),
 * nunca de uma lista escrita a mao: um glifo original novo ganha a cutscene sozinho. Black Flash, Dominio, Corte e Hidra nao
 * tem a familia, entao ficam de fora.
 *
 * <p>O servidor so decide e manda o inicio ({@link S2CCutscenePacket}); o enquadramento e do cliente
 * ({@code CutsceneDirector}), que ainda respeita a opcao {@code cutscenes} de cada jogador. NAO visto em jogo.
 */
public final class Cutscenes {
  private Cutscenes() {}

  /** Familia (campo {@code families} do glifo) que da direito a cutscene. */
  public static final String FAMILY = "original";
  /** Nome da regra de mundo (WorldRules) que liga e desliga a cutscene. */
  public static final String RULE = "cutscenes";
  /** Duracao mandada ao cliente: 2,5 s, o teto combinado (provisorio; ver docs/PERGUNTAS.md, "Revamp visual"). */
  public static final int TICKS = S2CCutscenePacket.MAX_TICKS;

  /** O glifo tem a familia original? (Le o registro carregado.) */
  public static boolean isEligible(ResourceLocation glyphId) {
    return glyphId != null && GlyphRegistry.get(glyphId).map(Cutscenes::hasFamily).orElse(false);
  }

  private static boolean hasFamily(GlyphDefinition def) {
    return def.families().contains(FAMILY);
  }

  /** Todos os glifos elegiveis hoje, em ordem alfabetica (copia: pode ser alterada). */
  public static Set<ResourceLocation> eligible() {
    Set<ResourceLocation> out = new TreeSet<>();
    GlyphRegistry.all().forEach((id, def) -> { if (hasFamily(def)) out.add(id); });
    return out;
  }

  /** A regra de mundo {@value #RULE} esta ligada? */
  public static boolean ruleOn() {
    return WorldRules.enabled(RULE);
  }

  /**
   * Manda a cutscene do glifo ao conjurador, se couber: o conjurador e um jogador conectado e nao e espectador, o glifo e
   * elegivel e a regra esta ligada. Ninguem mais recebe nada. Devolve se mandou.
   */
  public static boolean maybeSend(LivingEntity caster, ResourceLocation glyphId) {
    if (!(caster instanceof ServerPlayer player) || player.connection == null || player.isSpectator()) return false;
    if (!ruleOn() || !isEligible(glyphId)) return false;
    ModNetwork.sendCutscene(player, new S2CCutscenePacket(glyphId, TICKS));
    return true;
  }
}
