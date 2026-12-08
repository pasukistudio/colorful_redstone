package de.pasuki.colorful_redstone.fabric.client;

import de.pasuki.colorful_redstone.block.ColoredRedstoneWireBlock;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Set;

public final class ColorfulRedstoneFabricClient implements ClientModInitializer {
    private static final BlockTintSource WIRE_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return state.getBlock() instanceof ColoredRedstoneWireBlock wire
                    ? wire.getRenderColor(state.getValue(RedStoneWireBlock.POWER))
                    : -1;
        }

        @Override
        public Set<Property<?>> relevantProperties() {
            return Set.of(RedStoneWireBlock.POWER);
        }
    };

    @Override
    public void onInitializeClient() {
        Block[] coloredWireBlocks = ModBlocks.COLORED_REDSTONE_WIRES.values().stream()
                .map(supplier -> (Block) supplier.get())
                .toArray(Block[]::new);

        BlockColorRegistry.register(List.of(WIRE_TINT), coloredWireBlocks);
    }
}
