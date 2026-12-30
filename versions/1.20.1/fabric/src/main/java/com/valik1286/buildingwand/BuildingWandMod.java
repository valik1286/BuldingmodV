package com.valik1286.buildingwand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class BuildingWandMod implements ModInitializer {
    public static final String MOD_ID = "building_wand";
    public static final Item BUILDING_WAND = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "building_wand"),
            new BuildingWandItem(new Item.Properties().stacksTo(1))
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(BUILDING_WAND));
    }
}
