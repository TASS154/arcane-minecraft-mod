package com.arcane.inscription;

import com.arcane.glyph.GlyphCategory;
import com.arcane.glyph.GlyphDefinition;
import com.arcane.glyph.GlyphRegistry;
import com.arcane.glyph.ModifierScope;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Transforma uma inscricao (lista ordenada de glifos) em um plano de execucao.
 *
 * Regras:
 *  - Forma: entrega do feitico (parametros do glifo, limitados ao intervalo da definicao).
 *  - Efeito: entra no segmento aberto. Modificadores "previous_effect" valem para o efeito imediatamente
 *    anterior; se ainda nao houve efeito, valem para o proximo (as ordens Area,Dano e Dano,Area funcionam).
 *  - Grupo / Fim do Grupo: um modificador logo depois de Fim do Grupo vale para TODOS os efeitos do grupo.
 *  - Repeticao: duplica o efeito anterior (cada copia custa mana de novo).
 *  - Filtro: vale para o segmento aberto e para os seguintes.
 *  - Mais Proximo como PRIMEIRO filtro logo depois da forma (so modificadores no meio): vira entrega da forma
 *    ({@link com.arcane.execution.Seek}), nao filtro. Depois de outro filtro, continua filtro.
 *  - Condicao: abre um segmento novo que so roda se a condicao passar; "Apos Segundos" tambem o atrasa.
 *  - Modificador next_segment: abre um segmento novo que roda alguns segundos depois (nenhum glifo usa hoje: o Atraso
 *    foi cortado em 26 nov e virou Apos Segundos).
 *  - Modificador "delivery": altera a forma; "all": efeito anterior e forma.
 *  - O custo total cresce exponencialmente com o numero de glifos (SpellLimits).
 */
public final class InscriptionCompiler {
    private InscriptionCompiler() {}

    private static final class SegmentBuilder {
        Optional<CompiledExecutionPlan.ConditionGate> condition = Optional.empty();
        final List<CompiledExecutionPlan.EffectCallCompiled> effects = new ArrayList<>();
        final List<CompiledExecutionPlan.ChainRule> chainRules = new ArrayList<>();
        List<CompiledExecutionPlan.FilterSpec> filters = List.of();
        int delayTicks;

        boolean isEmpty() {
            return effects.isEmpty() && condition.isEmpty() && chainRules.isEmpty();
        }
    }

    /** Referencia estavel a um efeito ja compilado (segmento + posicao), para modificadores e grupos. */
    private record Slot(SegmentBuilder segment, int index) {
        CompiledExecutionPlan.EffectCallCompiled get() { return segment.effects.get(index); }
        void set(CompiledExecutionPlan.EffectCallCompiled effect) { segment.effects.set(index, effect); }
    }

    public static CompiledExecutionPlan compile(Inscription inscription) {
        List<SegmentBuilder> built = new ArrayList<>();
        SegmentBuilder current = new SegmentBuilder();
        // Ticks ja passados desde a conjuracao ate o trecho atual (soma dos atrasos anteriores).
        int elapsed = 0;
        List<CompiledExecutionPlan.FilterSpec> filters = new ArrayList<>();
        List<GlyphInstance> queuedEffectModifiers = new ArrayList<>();
        List<GlyphInstance> deliveryModifiers = new ArrayList<>();
        List<Slot> allEffects = new ArrayList<>();
        List<Integer> groupStarts = new ArrayList<>();
        int[] lastGroup = null; // [inicio, fim) em allEffects, valido ate o proximo efeito/forma/condicao
        ModifierApplicator.DeliverySpecCompiled delivery = null;
        double mana = 0;       // tudo que nao e efeito (formas, modificadores...): pago uma vez
        double effectMana = 0; // efeitos: repetem a cada pulso de uma zona
        // Potencia: cada glifo que ela afeta multiplica o custo dela (QA rodada 3, item 6). Soma o acrescimo aqui.
        double powerExtra = 0;
        GlyphDefinition formDef = null;
        int pierces = 0; // Perfurar: cada camada a mais na mesma magia custa o dobro da anterior
        int seekIndex = com.arcane.execution.Seek.firstAfterForm(inscription.glyphs());
        boolean seek = false;
        int index = -1;

        for (GlyphInstance instance : inscription.glyphs()) {
            index++;
            GlyphDefinition def = GlyphRegistry.getOrThrow(instance.glyphId());
            double glyphCost = def.manaCost(instance.parameters()) * def.formFactor(instance.parameters());
            if (instance.glyphId().getPath().equals("pierce")) glyphCost *= Math.pow(2, Math.min(20, pierces++));
            if (def.category() == GlyphCategory.EFFECT) effectMana += glyphCost; else mana += glyphCost;

            switch (def.category()) {
                case FORM -> {
                    lastGroup = null;
                    Map<String, Double> params = def.resolveParams(instance.parameters());
                    formDef = def;
                    delivery = new ModifierApplicator.DeliverySpecCompiled(instance.glyphId(), def.behavior().handler(),
                            params, params.getOrDefault("range", 16.0));
                }
                case EFFECT -> {
                    lastGroup = null;
                    CompiledExecutionPlan.EffectCallCompiled effect = new CompiledExecutionPlan.EffectCallCompiled(
                            instance.glyphId(), def.behavior().handler(), Map.copyOf(def.resolveParams(instance.parameters())),
                            def.behavior().magnitudeKeys());
                    double written = effectCost(effect);
                    for (GlyphInstance queued : queuedEffectModifiers) {
                        effect = applyToEffect(effect, queued);
                    }
                    // Custo pelo valor final (QA rodada 5, item 11): o que os modificadores enfileirados mudaram entra no preco.
                    if (!queuedEffectModifiers.isEmpty()) effectMana += effectCost(effect) - written;
                    queuedEffectModifiers.clear();
                    current.effects.add(effect);
                    allEffects.add(new Slot(current, current.effects.size() - 1));
                }
                case FILTER -> {
                    if (index == seekIndex && delivery != null
                            && com.arcane.execution.Seek.FORMS.contains(delivery.formId().getPath())) {
                        seek = true; // a forma mira sozinha o mais proximo: nao entra como filtro
                        break;
                    }
                    CompiledExecutionPlan.FilterSpec spec = new CompiledExecutionPlan.FilterSpec(instance.glyphId(), def.behavior().handler());
                    if (!filters.contains(spec)) filters.add(spec);
                }
                case MODIFIER -> {
                    ModifierScope scope = def.modifierScope().orElse(null);
                    if (scope == null) break;
                    switch (scope.target()) {
                        case "group_start" -> groupStarts.add(allEffects.size());
                        case "group_end" -> {
                            if (!groupStarts.isEmpty()) {
                                int start = groupStarts.remove(groupStarts.size() - 1);
                                lastGroup = start < allEffects.size() ? new int[] {start, allEffects.size()} : null;
                            }
                        }
                        case "previous", "previous_effect" -> {
                            double[] costDelta = new double[1];
                            int affected = applyToPrevious(allEffects, lastGroup, queuedEffectModifiers, instance, costDelta);
                            effectMana += costDelta[0];
                            // Sem efeito antes, a Potencia vale para o proximo: conta como um glifo afetado.
                            if (instance.glyphId().getPath().equals("power")) {
                                powerExtra += glyphCost * (Math.pow(SpellLimits.powerPerAffected(), Math.max(1, affected)) - 1.0);
                            }
                        }
                        case "delivery" -> deliveryModifiers.add(instance);
                        case "all" -> {
                            double[] costDelta = new double[1];
                            applyToPrevious(allEffects, lastGroup, queuedEffectModifiers, instance, costDelta);
                            effectMana += costDelta[0];
                            deliveryModifiers.add(instance);
                        }
                        case "repeat" -> {
                            if (!allEffects.isEmpty()) {
                                Slot last = allEffects.get(allEffects.size() - 1);
                                int times = (int) Math.round(def.resolveParam("times", instance.parameters()));
                                GlyphDefinition effectDef = GlyphRegistry.get(last.get().glyphId()).orElse(null);
                                for (int i = 1; i < times; i++) {
                                    last.segment().effects.add(last.get());
                                    allEffects.add(new Slot(last.segment(), last.segment().effects.size() - 1));
                                    if (effectDef != null) effectMana += effectDef.manaCost(last.get().parameters());
                                }
                            }
                        }
                        case "next_segment" -> {
                            double seconds = def.resolveParam(scope.delayParam().orElse("seconds"), instance.parameters());
                            flush(built, current, filters);
                            current = new SegmentBuilder();
                            // Atrasos em sequencia se somam: "depois de 1 s ... depois de 1 s" = 1 s e 2 s.
                            elapsed += (int) Math.round(seconds * 20);
                            current.delayTicks = elapsed;
                        }
                        default -> {
                        }
                    }
                }
                case CONDITION -> {
                    lastGroup = null;
                    flush(built, current, filters);
                    current = new SegmentBuilder();
                    current.condition = Optional.of(new CompiledExecutionPlan.ConditionGate(
                            instance.glyphId(), def.behavior().handler(), def.resolveParams(instance.parameters())));
                    if (def.parameters().containsKey("seconds")) {
                        elapsed += (int) Math.round(def.resolveParam("seconds", instance.parameters()) * 20);
                        current.delayTicks = elapsed;
                    }
                }
                case ACTIVATOR -> current.chainRules.add(new CompiledExecutionPlan.ChainRule("activate", built.size()));
            }
        }
        flush(built, current, filters);

        if (delivery == null) {
            delivery = new ModifierApplicator.DeliverySpecCompiled(
                    new ResourceLocation("arcane", "self"), new ResourceLocation("arcane", "self"), Map.of(), 3.0);
        }
        delivery = ModifierApplicator.applyDeliveryModifiers(delivery, deliveryModifiers);
        if (delivery.handler().getPath().equals("rainfall") && delivery.parameters().getOrDefault("zone_interval", 1.0) < 1.0) {
            // Chuva tem 1 pulso por segundo (QA rodada 5, item 8): uma Zona com intervalo menor nao acelera a chuva.
            java.util.Map<String, Double> pulse = new java.util.HashMap<>(delivery.parameters());
            pulse.put("zone_interval", 1.0);
            delivery = new ModifierApplicator.DeliverySpecCompiled(delivery.formId(), delivery.handler(), Map.copyOf(pulse), delivery.range());
        }
        if (seek) {
            Map<String, Double> withSeek = new java.util.HashMap<>(delivery.parameters());
            withSeek.put(com.arcane.execution.Seek.KEY, 1.0);
            delivery = new ModifierApplicator.DeliverySpecCompiled(delivery.formId(), delivery.handler(), Map.copyOf(withSeek), delivery.range());
        }

        List<CompiledExecutionPlan.ExecutionSegment> segments = new ArrayList<>();
        for (SegmentBuilder b : built) {
            segments.add(new CompiledExecutionPlan.ExecutionSegment(b.condition, b.filters, List.copyOf(b.effects),
                    List.copyOf(b.chainRules), b.delayTicks));
        }
        CompiledExecutionPlan.DeliverySpec spec = new CompiledExecutionPlan.DeliverySpec(
                delivery.formId(), delivery.handler(), delivery.parameters(), delivery.range());
        // Preco = (formas e modificadores + efeitos x pulsos da zona) x sobretaxa por glifo x area. A zona e o Dominio cobram
        // o dano entregue ao longo do tempo; a area cobra quanto do mundo a magia alcanca.
        double zone = SpellLimits.zoneMultiplier(delivery.parameters().getOrDefault("zone_seconds", 0.0), delivery.parameters().getOrDefault("zone_interval", 1.0));
        mana = (mana + powerExtra + effectMana * zone) * SpellLimits.multiplier(inscription.glyphs().size())
                * areaCostOf(formDef, delivery) * rangeCostOf(formDef, delivery);
        return new CompiledExecutionPlan(spec, List.copyOf(segments), (int) Math.ceil(mana), inscription.fingerprint());
    }

    private static final java.util.Set<String> REGION_FORMS = java.util.Set.of("aura", "wave", "pillar", "barrier", "rainfall");

    /** Fator de custo da area: raio (ou alcance, na Onda) final da forma contra o padrao do glifo, depois de Area e afins. */
    private static double areaCostOf(GlyphDefinition formDef, ModifierApplicator.DeliverySpecCompiled delivery) {
        if (formDef == null || !REGION_FORMS.contains(delivery.handler().getPath())) return 1.0;
        String key = formDef.parameters().containsKey("radius") ? "radius" : "range";
        var param = formDef.parameters().get(key);
        if (param == null || param.defaultValue() <= 0) return 1.0;
        return SpellLimits.areaCostFactor(delivery.parameters().getOrDefault(key, param.defaultValue()) / param.defaultValue());
    }

    /**
     * Fator de custo do alcance (Alcance, e o alcance de Toque e Raio): so sobe, como a area. As formas de area (Aura,
     * Onda, Pilar, Barreira) ja pagam pelo raio em {@link #areaCostOf}.
     */
    private static double rangeCostOf(GlyphDefinition formDef, ModifierApplicator.DeliverySpecCompiled delivery) {
        if (formDef == null || REGION_FORMS.contains(delivery.handler().getPath())) return 1.0;
        var param = formDef.parameters().get("range");
        if (param == null || param.defaultValue() <= 0) return 1.0;
        return SpellLimits.rangeCostFactor(delivery.parameters().getOrDefault("range", param.defaultValue()) / param.defaultValue());
    }

    /** Custo de mana de um efeito compilado pelo valor FINAL dos parametros (depois de Potencia, Duracao, Sobrecarga...). */
    private static double effectCost(CompiledExecutionPlan.EffectCallCompiled effect) {
        return GlyphRegistry.get(effect.glyphId()).map(def -> def.manaCost(effect.parameters())).orElse(0.0);
    }

    private static void flush(List<SegmentBuilder> built, SegmentBuilder segment,
                              List<CompiledExecutionPlan.FilterSpec> filters) {
        if (segment.isEmpty()) return;
        segment.filters = List.copyOf(filters);
        built.add(segment);
    }

    private static CompiledExecutionPlan.EffectCallCompiled applyToEffect(
            CompiledExecutionPlan.EffectCallCompiled effect, GlyphInstance modifier) {
        return GlyphRegistry.get(modifier.glyphId()).flatMap(GlyphDefinition::modifierScope)
                .map(scope -> ModifierApplicator.mutateEffect(effect, scope, modifier))
                .orElse(effect);
    }

    /**
     * Aplica ao efeito imediatamente anterior, ou a todos os efeitos do ultimo grupo fechado; sem efeito
     * nenhum ainda, enfileira para o proximo.
     */
    /** Aplica o modificador aos efeitos anteriores (ou ao proximo, se ainda nao ha nenhum). Devolve quantos foram afetados. */
    private static int applyToPrevious(List<Slot> allEffects, int[] lastGroup, List<GlyphInstance> queue, GlyphInstance modifier,
                                       double[] costDelta) {
        if (allEffects.isEmpty()) {
            queue.add(modifier);
            return 0;
        }
        int from = lastGroup != null ? lastGroup[0] : allEffects.size() - 1;
        int to = lastGroup != null ? lastGroup[1] : allEffects.size();
        for (int i = from; i < to; i++) {
            Slot slot = allEffects.get(i);
            CompiledExecutionPlan.EffectCallCompiled before = slot.get();
            CompiledExecutionPlan.EffectCallCompiled after = applyToEffect(before, modifier);
            costDelta[0] += effectCost(after) - effectCost(before);
            slot.set(after);
        }
        return to - from;
    }
}
