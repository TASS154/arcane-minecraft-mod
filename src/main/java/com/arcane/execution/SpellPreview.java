package com.arcane.execution;

import com.arcane.inscription.CompiledExecutionPlan;
import com.arcane.inscription.Inscription;
import com.arcane.inscription.InscriptionCompiler;
import com.arcane.inscription.InscriptionValidator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Previa de uma inscricao: descreve em linhas o que ela faz (forma, formato, alvos, efeitos) e AVISA das combinacoes
 * que nao fazem nada, em vez de ignora-las em silencio. Funcao pura sobre o plano compilado; o servidor a calcula e a
 * bancada mostra.
 */
public final class SpellPreview {
  private SpellPreview() {}

  private static String path(ResourceLocation id) { return id.getPath(); }

  private static Component name(ResourceLocation id) { return Component.translatable("glyph.arcane." + id.getPath()); }

  public static Component reachText(int mask) {
    List<Component> parts = new ArrayList<>();
    if ((mask & EffectReach.ENTITY) != 0) parts.add(Component.translatable("gui.arcane.preview.reach.entity"));
    if ((mask & EffectReach.BLOCK) != 0) parts.add(Component.translatable("gui.arcane.preview.reach.block"));
    if ((mask & EffectReach.POINT) != 0) parts.add(Component.translatable("gui.arcane.preview.reach.point"));
    if (parts.isEmpty()) return Component.translatable("gui.arcane.preview.reach.none");
    var out = Component.empty();
    for (int i = 0; i < parts.size(); i++) {
      if (i > 0) out.append(", ");
      out.append(parts.get(i));
    }
    return out;
  }

  public static List<Component> describe(Inscription inscription) {
    List<Component> lines = new ArrayList<>();
    var validation = InscriptionValidator.validate(inscription);
    if (!validation.valid()) {
      lines.add(Component.translatable("gui.arcane.preview.invalid", validation.message()).withStyle(ChatFormatting.RED));
      return lines;
    }
    CompiledExecutionPlan plan = InscriptionCompiler.compile(inscription);
    String form = path(plan.delivery().formId());
    int reach = EffectReach.ofForm(form);
    Seek.Mode seek = Seek.mode(inscription.glyphs(), form);
    if (seek == Seek.Mode.DELIVERY && !form.equals("pillar")) reach &= EffectReach.ENTITY; // mira uma criatura
    lines.add(Component.translatable("gui.arcane.preview.form", name(plan.delivery().formId()), reachText(reach)).withStyle(ChatFormatting.AQUA));
    // O verbo da forma (prompt de 26 nov, A2): o que so ela faz e como ela erra
    String verb = switch (form) {
      case "ray" -> "gui.arcane.preview.ray.no_air";
      case "focus" -> "gui.arcane.preview.focus.hint";
      case "pillar" -> "gui.arcane.preview.pillar.hint";
      case "rainfall" -> "gui.arcane.preview.rainfall.hint";
      case "projectile" -> "gui.arcane.preview.projectile.hint";
      default -> null;
    };
    if (verb != null) lines.add(Component.translatable(verb).withStyle(ChatFormatting.GRAY));
    if (form.equals("touch")) {
      lines.add(Component.translatable("gui.arcane.preview.touch.hint",
          Math.round((ExecutionContext.touchPowerBonus() - 1.0) * 100)).withStyle(ChatFormatting.GRAY));
    }
    if (seek == Seek.Mode.DELIVERY) {
      lines.add(Component.translatable("gui.arcane.preview.seek.delivery").withStyle(ChatFormatting.AQUA));
    } else if (seek == Seek.Mode.FILTER) {
      lines.add(Component.translatable("gui.arcane.preview.seek.filter").withStyle(ChatFormatting.GRAY));
    }

    var params = plan.delivery().parameters();
    boolean customRegion = params.containsKey("shape") || params.containsKey("origin");
    if (customRegion && EffectReach.usesRegion(form)) {
      int shape = ShapeGeometry.shapeOf(params.getOrDefault("shape", 0.0));
      String shapeKey = shape == ShapeGeometry.DEFAULT ? "default" : String.valueOf(shape);
      lines.add(Component.translatable("gui.arcane.preview.shape." + shapeKey,
          origin(params.getOrDefault("origin", 0.0))));
    } else if (customRegion) {
      lines.add(Component.translatable("gui.arcane.preview.warn.region_ignored", name(plan.delivery().formId())).withStyle(ChatFormatting.GOLD));
    }

    List<Component> warnings = new ArrayList<>();
    if (seek == Seek.Mode.IGNORED_BY_FORM) {
      warnings.add(Component.translatable("gui.arcane.preview.warn.seek_ignored", name(plan.delivery().formId())).withStyle(ChatFormatting.GOLD));
    }
    // Fase J: modificadores de Projetil fora da forma Projetil nao fazem nada; na forma, o orcamento pode cortar
    if (ProjectileMods.present(params)) {
      if (!"projectile".equals(form)) {
        warnings.add(Component.translatable("gui.arcane.preview.warn.projectile_mods_ignored", name(plan.delivery().formId())).withStyle(ChatFormatting.GOLD));
      } else {
        var asked = ProjectileMods.of(params);
        var got = ProjectileMods.budgeted(asked, ProjectileMods.limits().maxTriggers());
        if (!got.equals(asked)) {
          lines.add(Component.translatable("gui.arcane.preview.projectile_mods_degraded", got.ricochet(), got.fragment()).withStyle(ChatFormatting.GRAY));
        }
      }
    }
    boolean zone = params.getOrDefault("zone_seconds", 0.0) > 0.0;
    if (zone && form.startsWith("summon_")) {
      warnings.add(Component.translatable("gui.arcane.preview.warn.zone_summon").withStyle(ChatFormatting.GOLD));
    } else if (zone) {
      lines.add(Component.translatable("gui.arcane.preview.zone", trim(params.get("zone_seconds")), trim(params.getOrDefault("zone_interval", 1.0))));
    }
    for (CompiledExecutionPlan.ExecutionSegment segment : plan.segments()) {
      int mask = reach;
      for (var filter : segment.filters()) mask = EffectReach.afterFilter(path(filter.filterId()), mask);
      if (Zones.isZoneEventSegment(segment) && !(zone && !form.startsWith("summon_"))) {
        warnings.add(Component.translatable("gui.arcane.preview.warn.zone_event_without_zone").withStyle(ChatFormatting.GOLD));
      }
      segment.condition().ifPresent(c -> lines.add(Component.translatable("gui.arcane.preview.condition", name(c.conditionId())).withStyle(ChatFormatting.GRAY)));
      for (var effect : segment.effects()) {
        int acts = EffectReach.ofEffect(path(effect.glyphId()));
        int hit = acts & mask;
        if (Chain.enabled(EffectCall.fromCompiled(effect)) && !EffectReach.chainable(path(effect.glyphId()))) {
          warnings.add(Component.translatable("gui.arcane.preview.warn.chain_unsupported", name(effect.glyphId())).withStyle(ChatFormatting.GOLD));
        }
        if (EffectReach.independent(path(effect.glyphId()))) {
          lines.add(Component.translatable("gui.arcane.preview.effect.free", name(effect.glyphId())));
        } else if (hit == 0) {
          warnings.add(Component.translatable("gui.arcane.preview.warn.noop", name(effect.glyphId()), reachText(mask), reachText(acts)).withStyle(ChatFormatting.GOLD));
        } else {
          lines.add(Component.translatable("gui.arcane.preview.effect", name(effect.glyphId()), reachText(hit)));
        }
      }
    }
    lines.addAll(warnings);
    return lines;
  }

  private static String trim(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v); }

  private static Component origin(double v) {
    String key = v >= 0.5 ? "aim" : v <= -0.5 ? "self" : "default";
    return Component.translatable("gui.arcane.preview.origin." + key);
  }
}
