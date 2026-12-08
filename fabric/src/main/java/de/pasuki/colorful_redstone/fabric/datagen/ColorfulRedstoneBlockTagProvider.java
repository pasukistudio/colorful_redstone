package de.pasuki.colorful_redstone.fabric.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import de.pasuki.colorful_redstone.ColorfulRedstone;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.CompletableFuture;

public class ColorfulRedstoneBlockTagProvider implements DataProvider {
    private final PackOutput.PathProvider blockTags;

    public ColorfulRedstoneBlockTagProvider(FabricDataOutput output) {
        this.blockTags = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags/block");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput writer) {
        return CompletableFuture.allOf(writeColoredWiresTag(writer), writeMineablePickaxeTag(writer));
    }

    private CompletableFuture<?> writeColoredWiresTag(CachedOutput writer) {
        JsonObject root = new JsonObject();
        root.addProperty("replace", false);

        JsonArray values = new JsonArray();
        for (var color : ModBlocks.supportedColors()) {
            values.add(ColorfulRedstone.MOD_ID + ":" + ModBlocks.stoneDustId(color));
        }
        root.add("values", values);

        return DataProvider.saveStable(writer, root, blockTags.json(ColorfulRedstone.id("colored_redstone_wires")));
    }

    // Colored redstone blocks need a pickaxe to drop, just like the vanilla block they copy.
    private CompletableFuture<?> writeMineablePickaxeTag(CachedOutput writer) {
        JsonObject root = new JsonObject();
        root.addProperty("replace", false);

        JsonArray values = new JsonArray();
        for (var color : ModBlocks.supportedColors()) {
            values.add(ColorfulRedstone.MOD_ID + ":" + ModBlocks.stoneBlockId(color));
        }
        root.add("values", values);

        return DataProvider.saveStable(writer, root, blockTags.json(ResourceLocation.withDefaultNamespace("mineable/pickaxe")));
    }

    @Override
    public String getName() {
        return "Colorful Redstone Block Tags";
    }
}

