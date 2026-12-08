package de.pasuki.colorful_redstone.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    /** Adds all items of the mod to a creative tab, in the order they are declared. */
    public static void addTo(Consumer<ItemLike> output) {
        for (ModRegistry.Entry<Item> item : ModItems.ITEMS) {
            output.accept(item.get());
        }
    }
}
