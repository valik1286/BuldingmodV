package com.valik1286.buildingwand;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

@Mod(modid = BuildingWandMod.MOD_ID, name = "Building Wand", version = "1.0.0",
     acceptedMinecraftVersions = "[1.12.2]")
public class BuildingWandMod {
    public static final String MOD_ID = "building_wand";
    public static Item BUILDING_WAND = new ItemBuildingWand();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.register(BUILDING_WAND);
    }
}
