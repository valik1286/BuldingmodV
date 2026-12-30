package com.valik1286.buildingwand;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(BuildingWandMod.MOD_ID)
public class BuildingWandMod {
    public static final String MOD_ID = "building_wand";
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> BUILDING_WAND =
            ITEMS.register("building_wand", () ->
                    new BuildingWandItem(new Item.Properties().tab(ItemGroup.TAB_TOOLS).stacksTo(1)));

    public BuildingWandMod() {
        ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
