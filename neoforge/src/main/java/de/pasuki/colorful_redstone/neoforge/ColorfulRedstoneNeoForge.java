package de.pasuki.colorful_redstone.neoforge;

import de.pasuki.colorful_redstone.ColorfulRedstone;
import de.pasuki.colorful_redstone.registry.ModBlockEntityCompat;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import de.pasuki.colorful_redstone.registry.ModCreativeTabs;
import de.pasuki.colorful_redstone.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ColorfulRedstone.MOD_ID)
public final class ColorfulRedstoneNeoForge {
    public ColorfulRedstoneNeoForge(IEventBus modBus) {
        DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, ColorfulRedstone.MOD_ID);
        ModBlocks.BLOCKS.registerAll(blocks::register);
        blocks.register(modBus);

        DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, ColorfulRedstone.MOD_ID);
        ModItems.ITEMS.registerAll(items::register);
        items.register(modBus);

        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(ModBlockEntityCompat::register));
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
                ModCreativeTabs.addTo(event::accept);
            }
        });

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ColorfulRedstoneNeoForgeClient.register(modBus);
        }
    }
}
