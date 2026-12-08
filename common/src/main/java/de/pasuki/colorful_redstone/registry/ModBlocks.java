package de.pasuki.colorful_redstone.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import de.pasuki.colorful_redstone.ColorfulRedstone;
import de.pasuki.colorful_redstone.block.ColoredComparatorBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneTorchBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneWallTorchBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneWireBlock;
import de.pasuki.colorful_redstone.block.ColoredRepeaterBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ColorfulRedstone.MOD_ID, Registries.BLOCK);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_WIRES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_BLOCKS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_TORCHES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_WALL_TORCHES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_REPEATERS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, RegistrySupplier<Block>> COLORED_REDSTONE_COMPARATORS = new EnumMap<>(DyeColor.class);

    private static final DyeColor[] SUPPORTED_COLORS = Arrays.stream(DyeColor.values())
            .filter(color -> color != DyeColor.RED)
            .toArray(DyeColor[]::new);

    static {
        for (DyeColor color : SUPPORTED_COLORS) {
            COLORED_REDSTONE_WIRES.put(color, BLOCKS.register(stoneDustId(color), () ->
                    new ColoredRedstoneWireBlock(color, copyOf(Blocks.REDSTONE_WIRE, stoneDustId(color)))));

            COLORED_REDSTONE_BLOCKS.put(color, BLOCKS.register(stoneBlockId(color), () ->
                    new ColoredRedstoneBlock(color, copyOf(Blocks.REDSTONE_BLOCK, stoneBlockId(color)))));

            COLORED_REDSTONE_TORCHES.put(color, BLOCKS.register(stoneTorchId(color), () ->
                    new ColoredRedstoneTorchBlock(color, copyOf(Blocks.REDSTONE_TORCH, stoneTorchId(color)))));

            COLORED_REDSTONE_WALL_TORCHES.put(color, BLOCKS.register(stoneWallTorchId(color), () ->
                    new ColoredRedstoneWallTorchBlock(color, wallTorchProperties(color))));

            COLORED_REDSTONE_REPEATERS.put(color, BLOCKS.register(stoneRepeaterId(color), () ->
                    new ColoredRepeaterBlock(color, copyOf(Blocks.REPEATER, stoneRepeaterId(color)))));

            COLORED_REDSTONE_COMPARATORS.put(color, BLOCKS.register(stoneComparatorId(color), () ->
                    new ColoredComparatorBlock(color, copyOf(Blocks.COMPARATOR, stoneComparatorId(color)))));
        }
    }

    private ModBlocks() {
    }

    private static BlockBehaviour.Properties copyOf(Block vanilla, String name) {
        return BlockBehaviour.Properties.ofFullCopy(vanilla)
                .setId(ResourceKey.create(Registries.BLOCK, ColorfulRedstone.id(name)));
    }

    // The vanilla wall torch pins its loot table and name to the standing torch, so both have to be replaced.
    private static BlockBehaviour.Properties wallTorchProperties(DyeColor color) {
        String name = stoneWallTorchId(color);
        return copyOf(Blocks.REDSTONE_WALL_TORCH, name)
                .overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, ColorfulRedstone.id("blocks/" + name))))
                .overrideDescription("block." + ColorfulRedstone.MOD_ID + "." + stoneTorchId(color));
    }

    public static DyeColor[] supportedColors() {
        return SUPPORTED_COLORS;
    }

    public static String stoneDustId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_dust";
    }

    public static String stoneBlockId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_block";
    }

    public static String stoneTorchId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_torch";
    }

    public static String stoneWallTorchId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_wall_torch";
    }

    public static String stoneRepeaterId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_repeater";
    }

    public static String stoneComparatorId(DyeColor color) {
        return color.getName().toLowerCase(Locale.ROOT) + "stone_comparator";
    }

    public static void register() {
        BLOCKS.register();
    }
}
