package de.pasuki.colorful_redstone.neoforge;

import de.pasuki.colorful_redstone.block.ColoredRedstoneWireBlock;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.List;
import java.util.Set;

public final class ColorfulRedstoneNeoForgeClient {
    private static final BlockTintSource WIRE_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return state.getBlock() instanceof ColoredRedstoneWireBlock wire
                    ? wire.getRenderColor(state.getValue(RedstoneWireBlock.POWER))
                    : -1;
        }

        @Override
        public Set<Property<?>> relevantProperties() {
            return Set.of(RedstoneWireBlock.POWER);
        }
    };

    private ColorfulRedstoneNeoForgeClient() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ColorfulRedstoneNeoForgeClient::onRegisterBlockColors);
    }

    private static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        Block[] blocks = ModBlocks.COLORED_REDSTONE_WIRES.values().stream()
                .map(supplier -> (Block) supplier.get())
                .toArray(Block[]::new);

        event.register(List.of(WIRE_TINT), blocks);
    }
}
