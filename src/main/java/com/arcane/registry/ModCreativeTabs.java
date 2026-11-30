package com.arcane.registry;

import com.arcane.ArcaneMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcaneMod.MODID);

    public static final RegistryObject<CreativeModeTab> ARCANE = TABS.register("arcane", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.arcane"))
            .icon(() -> new ItemStack(ModItems.ARCANE_PEN.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.ARCANE_WORKBENCH.get());
                output.accept(ModItems.MANA_CRYSTAL.get());
                output.accept(ModItems.MANA_CRYSTAL_FRAGMENT.get());
                output.accept(ModItems.ARCANE_ALTAR.get());
                output.accept(ModItems.ARCANE_COMPASS.get());
                output.accept(ModItems.PERFECT_COMPASS.get());
                output.accept(ModItems.ARCANE_CHALK.get());
                output.accept(ModItems.ARCANE_PEN.get());
                output.accept(ModItems.FOOD_PEN.get());
                output.accept(ModItems.WEAPON_PEN.get());
                output.accept(ModItems.POTION_PEN.get());
                output.accept(ModItems.REDSTONE_PEN.get());
                output.accept(ModItems.SCEPTER.get());
                output.accept(ModItems.PHOENIX_PEN.get());
                output.accept(ModItems.CREATURE_PEN.get());
                output.accept(ModItems.EARTH_PEN.get());
                output.accept(ModItems.STONE_PEN.get());
                output.accept(ModItems.METAL_PEN.get());
                output.accept(ModItems.SNOW_PEN.get());
                output.accept(ModItems.WOOD_PEN.get());
                output.accept(ModItems.COMMON_INK.get());
                output.accept(ModItems.MANA_SURGE_POTION.get());
                output.accept(ModItems.MANA_VESSEL_POTION.get());
                output.accept(ModItems.BLOOD_INK.get());
                output.accept(ModItems.INVISIBLE_INK.get());
                output.accept(ModItems.PERMANENT_INK.get());
                output.accept(ModItems.MIXED_COMMON_INK.get());
                output.accept(ModItems.MIXED_BLOOD_INK.get());
                output.accept(ModItems.MIXED_INVISIBLE_INK.get());
                output.accept(ModItems.SOLVENT_POWDER.get());
                output.accept(ModItems.SEALED_CREATURE.get());
                output.accept(ModItems.MANA_COMPASS.get());
                output.accept(ModItems.ARCANE_BRICKS.get());
                output.accept(ModItems.CHISELED_ARCANE_BRICKS.get());
                output.accept(ModItems.RUNE_LAMP.get());
                output.accept(ModItems.GRIMOIRE.get());
                output.accept(ModItems.ARCANE_PAGE.get());
                output.accept(ModItems.GLYPH_NOTE.get());
                output.accept(ModItems.ARCANE_MASK.get());
                output.accept(ModItems.INSULATING_CLOAK.get());
                output.accept(ModItems.GLYPH_PROJECTOR.get());
                output.accept(ModItems.SYMMETRY_MIRROR.get());
                output.accept(ModItems.NPC_MAGE_SPAWN_EGG.get());
                output.accept(ModItems.TRAINING_DUMMY.get());
            }).build());

    private ModCreativeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
