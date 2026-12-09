package com.arcane.registry;

import com.arcane.ArcaneMod;
import com.arcane.entity.ArcaneProjectileEntity;
import com.arcane.entity.GrimoireEntity;
import com.arcane.entity.NPCMageEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArcaneMod.MODID);

    public static final RegistryObject<EntityType<GrimoireEntity>> GRIMOIRE = ENTITIES.register("grimoire",
            () -> EntityType.Builder.<GrimoireEntity>of(GrimoireEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.8f).clientTrackingRange(8).updateInterval(2).build("grimoire"));

    public static final RegistryObject<EntityType<ArcaneProjectileEntity>> ARCANE_PROJECTILE = ENTITIES.register("arcane_projectile",
            () -> EntityType.Builder.<ArcaneProjectileEntity>of(ArcaneProjectileEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("arcane_projectile"));

    public static final RegistryObject<EntityType<NPCMageEntity>> NPC_MAGE = ENTITIES.register("npc_mage",
            () -> EntityType.Builder.<NPCMageEntity>of(NPCMageEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f).clientTrackingRange(8).build("npc_mage"));

    public static final RegistryObject<EntityType<com.arcane.entity.IllusionEntity>> ILLUSION = ENTITIES.register("illusion",
            () -> EntityType.Builder.<com.arcane.entity.IllusionEntity>of(com.arcane.entity.IllusionEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("illusion"));

    public static final RegistryObject<EntityType<com.arcane.entity.SpectralWolfEntity>> SPECTRAL_WOLF = ENTITIES.register("spectral_wolf",
            () -> EntityType.Builder.<com.arcane.entity.SpectralWolfEntity>of(com.arcane.entity.SpectralWolfEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 0.85f).clientTrackingRange(10).build("spectral_wolf"));

    public static final RegistryObject<EntityType<com.arcane.entity.ArcaneGolemEntity>> ARCANE_GOLEM = ENTITIES.register("arcane_golem",
            () -> EntityType.Builder.<com.arcane.entity.ArcaneGolemEntity>of(com.arcane.entity.ArcaneGolemEntity::new, MobCategory.MISC)
                    .sized(1.4f, 2.7f).clientTrackingRange(10).build("arcane_golem"));

    /** Hidra dos covis: o tamanho base e o da recem-nascida; o estagio escala (ver HydraEntity.getDimensions). */
    public static final RegistryObject<EntityType<com.arcane.entity.HydraEntity>> HYDRA = ENTITIES.register("hydra",
            () -> EntityType.Builder.<com.arcane.entity.HydraEntity>of(com.arcane.entity.HydraEntity::new, MobCategory.MONSTER)
                    .sized(1.6f, 1.6f).clientTrackingRange(16).fireImmune().build("hydra"));

    /** Boneco de Treino Arcano (Fase H): mede dano, nunca morre. */
    /** Guardiao de Ruina (Fase N): mini-chefe das Ruinas Arcanas. */
    public static final RegistryObject<EntityType<com.arcane.entity.RuinGuardianEntity>> RUIN_GUARDIAN = ENTITIES.register("ruin_guardian",
            () -> EntityType.Builder.<com.arcane.entity.RuinGuardianEntity>of(com.arcane.entity.RuinGuardianEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.1f).clientTrackingRange(10).build("ruin_guardian"));
    /** Rastejador de Pedra: guardiao novo (so pelo comando /arcane crawler; sem nascer natural). */
    public static final RegistryObject<EntityType<com.arcane.entity.StoneCrawlerEntity>> STONE_CRAWLER = ENTITIES.register("stone_crawler",
            () -> EntityType.Builder.<com.arcane.entity.StoneCrawlerEntity>of(com.arcane.entity.StoneCrawlerEntity::new, MobCategory.MONSTER)
                    .sized(com.arcane.entity.StoneCrawlers.WIDTH, com.arcane.entity.StoneCrawlers.HEIGHT).clientTrackingRange(10).build("stone_crawler"));
    public static final RegistryObject<EntityType<com.arcane.entity.ArcaneDummyEntity>> TRAINING_DUMMY = ENTITIES.register("training_dummy",
            () -> EntityType.Builder.<com.arcane.entity.ArcaneDummyEntity>of(com.arcane.entity.ArcaneDummyEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.95f).clientTrackingRange(10).build("training_dummy"));

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
