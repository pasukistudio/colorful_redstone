package de.pasuki.colorful_redstone.registry;

import de.pasuki.colorful_redstone.ColorfulRedstone;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;

import java.util.Map;

public final class ModItems {
    public static final ModRegistry<Item> ITEMS = new ModRegistry<>();

    static {
        for (Map.Entry<DyeColor, ModRegistry.Entry<Block>> entry : ModBlocks.COLORED_REDSTONE_WIRES.entrySet()) {
            DyeColor color = entry.getKey();
            registerNamedBlockItem(ModBlocks.stoneDustId(color), entry.getValue());
        }

        for (Map.Entry<DyeColor, ModRegistry.Entry<Block>> entry : ModBlocks.COLORED_REDSTONE_BLOCKS.entrySet()) {
            DyeColor color = entry.getKey();
            registerNamedBlockItem(ModBlocks.stoneBlockId(color), entry.getValue());
        }

        for (Map.Entry<DyeColor, ModRegistry.Entry<Block>> entry : ModBlocks.COLORED_REDSTONE_TORCHES.entrySet()) {
            DyeColor color = entry.getKey();
            ModRegistry.Entry<Block> standingTorch = entry.getValue();
            ModRegistry.Entry<Block> wallTorch = ModBlocks.COLORED_REDSTONE_WALL_TORCHES.get(color);
            String name = ModBlocks.stoneTorchId(color);
            ITEMS.register(name, () -> new StandingAndWallBlockItem(standingTorch.get(), wallTorch.get(), Direction.DOWN,
                    properties(name).useBlockDescriptionPrefix()));
        }

        for (Map.Entry<DyeColor, ModRegistry.Entry<Block>> entry : ModBlocks.COLORED_REDSTONE_REPEATERS.entrySet()) {
            DyeColor color = entry.getKey();
            registerNamedBlockItem(ModBlocks.stoneRepeaterId(color), entry.getValue());
        }

        for (Map.Entry<DyeColor, ModRegistry.Entry<Block>> entry : ModBlocks.COLORED_REDSTONE_COMPARATORS.entrySet()) {
            DyeColor color = entry.getKey();
            registerNamedBlockItem(ModBlocks.stoneComparatorId(color), entry.getValue());
        }
    }

    private static void registerNamedBlockItem(String name, ModRegistry.Entry<Block> block) {
        ITEMS.register(name, () -> new BlockItem(block.get(), properties(name).useItemDescriptionPrefix()));
    }

    private static Item.Properties properties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ColorfulRedstone.id(name)));
    }

    private ModItems() {
    }
}
