package de.pasuki.colorful_redstone.fabric;

import de.pasuki.colorful_redstone.ColorfulRedstone;
import de.pasuki.colorful_redstone.registry.ModBlockEntityCompat;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import de.pasuki.colorful_redstone.registry.ModCreativeTabs;
import de.pasuki.colorful_redstone.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public final class ColorfulRedstoneFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Blocks first, the items are built from them.
        ModBlocks.BLOCKS.registerAll((name, block) ->
                Registry.register(BuiltInRegistries.BLOCK, ColorfulRedstone.id(name), block.get()));
        ModItems.ITEMS.registerAll((name, item) ->
                Registry.register(BuiltInRegistries.ITEM, ColorfulRedstone.id(name), item.get()));

        ModBlockEntityCompat.register();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
                .register(output -> ModCreativeTabs.addTo(output::accept));
    }
}
