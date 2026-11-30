package com.arcane.gametest;

import com.arcane.ArcaneMod;
import com.arcane.discovery.DiscoveryColumns;
import com.arcane.discovery.DiscoveryHooks;
import com.arcane.discovery.DiscoveryService;
import com.arcane.entity.GrimoireEntity;
import com.arcane.grimoire.GlyphKnowledge;
import com.arcane.grimoire.GrimoireAttachments;
import com.arcane.inscription.GlyphInstance;
import com.arcane.inscription.Inscription;
import com.arcane.item.GrimoireItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Grimorio caido (entidade parada, vazio, esfera do vazio), descoberta de glifos pelas fontes da planilha e o fim da
 * zona com o conjurador ausente (QA rodada 5, itens 3 e 4).
 */
@GameTestHolder(ArcaneMod.MODID)
@PrefixGameTestTemplate(false)
public class GrimoireVoidGameTests extends GameTestSupport {

  @GameTest(template = "empty")
  public static void fallenGrimoireIsAStationaryEntityThatNothingDestroys(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h);
    var stack = GrimoireItem.createFor(owner, null);
    var at = h.absoluteVec(new Vec3(3.5, 2, 3.5));
    var g = GrimoireEntity.fallen(h.getLevel(), at, stack, owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    h.assertTrue(g.isFallen(), "o grimorio caido e uma entidade parada");
    h.assertTrue(!g.hurt(h.getLevel().damageSources().inFire(), 10f) && g.isAlive(), "fogo nao destroi o grimorio caido");
    h.assertTrue(!g.hurt(h.getLevel().damageSources().lava(), 10f) && g.isAlive(), "lava nao destroi o grimorio caido");
    h.assertTrue(!g.hurt(h.getLevel().damageSources().generic(), 10f) && g.isAlive(), "ataque nao destroi o grimorio caido");
    h.assertTrue(g.isInvulnerableTo(h.getLevel().damageSources().explosion(null, null)), "explosao nao o destroi");
    g.kill();
    h.assertTrue(g.isAlive(), "/kill nao mata o grimorio caido");
    g.discard();
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void droppedOwnedGrimoireBecomesAStationaryEntityNotAnItem(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h);
    var stack = GrimoireItem.createFor(owner, new net.minecraft.nbt.CompoundTag());
    var at = h.absoluteVec(new Vec3(3.5, 2, 3.5));
    var item = new ItemEntity(h.getLevel(), at.x, at.y, at.z, stack);
    h.getLevel().addFreshEntity(item);
    var box = new AABB(at.x - 3, at.y - 3, at.z - 3, at.x + 3, at.y + 3, at.z + 3);
    // O evento de entrada foi cancelado: nenhum item do grimorio com dono fica no mundo.
    var items = h.getLevel().getEntitiesOfClass(ItemEntity.class, box, it -> GrimoireItem.contents(it.getItem()) != null);
    h.assertTrue(items.isEmpty(), "o item do grimorio com dono nao fica no chao");
    var fallen = h.getLevel().getEntitiesOfClass(GrimoireEntity.class, box, GrimoireEntity::isFallen);
    h.assertTrue(fallen.size() == 1, "vira uma entidade parada do mesmo dono");
    h.assertTrue(GrimoireItem.isOwnedBy(fallen.get(0).fallenStack(), owner.getUUID()), "a entidade guarda o grimorio do dono");
    fallen.forEach(GrimoireEntity::discard);
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void fallenGrimoireInTheVoidGoesBackToTheSpawnNotLost(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h); // nao esta no mundo: o ponto seguro cai no spawn do mundo
    var level = h.getLevel();
    var g = GrimoireEntity.fallen(level, h.absoluteVec(new Vec3(3.5, 2, 3.5)), GrimoireItem.createFor(owner, null), owner.getUUID(), 1);
    level.addFreshEntity(g);
    g.setPos(g.getX(), level.getMinBuildHeight() - 100, g.getZ());
    g.checkBelowWorld();
    h.assertTrue(!g.isAlive(), "a queda no vazio tira a entidade de la");
    var overworld = level.getServer().overworld();
    BlockPos spawn = overworld.getSharedSpawnPos();
    var back = overworld.getEntitiesOfClass(GrimoireEntity.class, AABB.ofSize(Vec3.atCenterOf(spawn), 6, 6, 6),
        e -> e.isFallen() && owner.getUUID().equals(e.ownerUuid().orElse(null)));
    h.assertTrue(back.size() == 1, "o grimorio volta ao ponto seguro do dono, nunca some");
    back.forEach(GrimoireEntity::discard);
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void captureByVoidTakesTheGrimoireToTheMarkedPointAfterTheWindow(GameTestHelper h) {
    floor(h);
    var owner = casterWith(h);
    var at = h.absoluteVec(new Vec3(3.5, 2, 3.5));
    var g = GrimoireEntity.fallen(h.getLevel(), at, GrimoireItem.createFor(owner, null), owner.getUUID(), 1);
    h.getLevel().addFreshEntity(g);
    long now = h.getLevel().getGameTime();
    g.captureByVoid(at, now, 60);
    h.assertTrue(g.voidDeadline() == now + 60 * 20L, "a janela da esfera do vazio e de 60 s");
    h.assertTrue(g.getY() > h.getLevel().getMinBuildHeight() - 1, "dentro da esfera ele ainda esta no mundo");
    // Passa a janela (sem esperar 60 s reais): o relogio do teste avanca pelo deadline.
    g.captureByVoid(at, now - 60 * 20L - 1, 60);
    g.tick();
    h.assertTrue(g.getY() < h.getLevel().getMinBuildHeight() && g.getY() > h.getLevel().getMinBuildHeight() - 64,
        "depois da janela ele vai para o ponto marcado no vazio (abaixo do piso, sem cair no limite)");
    h.assertTrue(g.isAlive(), "o ponto marcado no vazio nao o faz sumir");
    g.discard();
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void experimentsNoLongerTeachAnyGlyph(GameTestHelper h) {
    var player = TestPlayers.add(h, casterWith(h));
    var glyph = new ResourceLocation("arcane", "thunder");
    var grimoire = GrimoireAttachments.get(player).orElseThrow();
    DiscoveryService.onExperiment(player, List.of(glyph, glyph, glyph, glyph));
    h.assertTrue(!grimoire.knowsGlyph(glyph, GlyphKnowledge.SUSPECTED), "quatro experimentos nao descobrem o glifo");
    h.succeed();
  }

  /** Toda magia de efeito tem coluna na planilha (senao a descoberta dela nao teria fonte). */
  @GameTest(template = "empty")
  public static void everyEffectGlyphIsClassifiedInTheDiscoveryTable(GameTestHelper h) {
    List<String> missing = new java.util.ArrayList<>();
    for (String id : glyphsOf(com.arcane.glyph.GlyphCategory.EFFECT, true)) {
      if (DiscoveryColumns.of(id) == null) missing.add(id);
    }
    h.assertTrue(missing.isEmpty(), "efeitos sem coluna na planilha: " + missing);
    h.assertTrue(DiscoveryColumns.COUNT >= glyphsOf(com.arcane.glyph.GlyphCategory.EFFECT, true).size(), "a planilha cobre todos os efeitos");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void hitByAnEffectDiscoversItsGlyph(GameTestHelper h) {
    var player = TestPlayers.add(h, casterWith(h));
    var glyph = new ResourceLocation("arcane", "thunder");
    var grimoire = GrimoireAttachments.get(player).orElseThrow();
    h.assertTrue(!grimoire.knowsGlyph(glyph, GlyphKnowledge.SUSPECTED), "antes do efeito o glifo e desconhecido");
    DiscoveryService.onEffectHit(player, glyph);
    h.assertTrue(grimoire.knowsGlyph(glyph, GlyphKnowledge.IDENTIFIED), "quem sofreu o efeito descobre o glifo como identificado");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void visualGlyphsBelongToTheSeenColumnAndOthersToTheHitColumn(GameTestHelper h) {
    h.assertTrue(DiscoveryColumns.of("petrify") == DiscoveryColumns.Column.SEEN, "Petrificar e so vendo");
    h.assertTrue(DiscoveryColumns.of("damage") == DiscoveryColumns.Column.OTHERS, "Dano e afetando os outros");
    h.assertTrue(DiscoveryColumns.of("heal") == DiscoveryColumns.Column.SELF, "Cura e afetando voce mesmo");
    h.assertTrue(DiscoveryColumns.of("nao_existe") == null, "efeito fora da planilha nao tem coluna");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void invisibleInkTrapRevealsNothingButVisibleInkRevealsItsGlyphs(GameTestHelper h) {
    var player = TestPlayers.add(h, casterWith(h));
    var grimoire = GrimoireAttachments.get(player).orElseThrow();
    // casterWith ja ensina self/aura/damage/float/telekinesis: a armadilha usa glifos que o jogador ainda nao tem.
    var spell = new Inscription(List.of(g("thunder"), g("fire", "amount", 2.0)));
    var blood = new ResourceLocation("arcane", "blood");
    var invisible = new ResourceLocation("arcane", "invisible");
    DiscoveryHooks.trapTriggered(player, spell, invisible);
    h.assertTrue(!grimoire.knowsGlyph(new ResourceLocation("arcane", "fire"), GlyphKnowledge.SUSPECTED), "tinta invisivel nao revela a armadilha");
    DiscoveryHooks.trapTriggered(player, spell, blood);
    h.assertTrue(grimoire.knowsGlyph(new ResourceLocation("arcane", "fire"), GlyphKnowledge.IDENTIFIED), "armadilha visivel revela os glifos de quem e atingido");
    h.assertTrue(grimoire.knowsGlyph(new ResourceLocation("arcane", "thunder"), GlyphKnowledge.IDENTIFIED), "todos os glifos da armadilha");
    h.succeed();
  }

  @GameTest(template = "empty")
  public static void viewerNeedsToLookAtTheSpotToSeeAnEffect(GameTestHelper h) {
    var player = TestPlayers.add(h, casterWith(h));
    player.setYRot(0);
    player.setXRot(0);
    Vec3 eye = player.getEyePosition();
    // Yaw 0 olha para +Z. Ponto na frente: visto. Atras: nao.
    Vec3 front = eye.add(0, 0, 6);
    Vec3 behind = eye.add(0, 0, -6);
    h.assertTrue(DiscoveryHooks.sees(player, front), "quem olha para o efeito o ve");
    h.assertTrue(!DiscoveryHooks.sees(player, behind), "quem esta de costas nao ve");
    h.succeed();
  }

  /** Zona e estado global: lote proprio, para a aura nao atingir os testes vizinhos (ver o pilar em FormVerbGameTests). */
  @GameTest(template = "empty", batch = "zone_caster_gone")
  public static void zoneEndStillFiresWhenTheCasterIsGone(GameTestHelper h) {
    floor(h);
    Pig caster = pig(h, 3, 3);
    var victim = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 1, 4));
    float before = victim.getHealth();
    cast(h, caster, g("aura"), g("zone", "seconds", 30.0), g("on_zone_end"), g("damage", "amount", 1.0));
    h.runAfterDelay(10, () -> {
      h.assertTrue(victim.getHealth() >= before, "a zona ainda nao acabou");
      caster.discard();
      h.runAfterDelay(4, () -> {
        h.assertTrue(victim.getHealth() < before, "o conjurador saiu: 'Quando a zona acabar' ainda dispara");
        h.assertTrue(com.arcane.execution.Zones.activeFor(caster.getUUID()) == 0, "zona encerrada");
        h.succeed();
      });
    });
  }
}
