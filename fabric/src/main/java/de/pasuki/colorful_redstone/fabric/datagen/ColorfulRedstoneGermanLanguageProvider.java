package de.pasuki.colorful_redstone.fabric.datagen;

import com.google.gson.JsonObject;
import de.pasuki.colorful_redstone.datagen.ModLanguageEntries;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

import java.util.concurrent.CompletableFuture;

public class ColorfulRedstoneGermanLanguageProvider implements DataProvider {
    private final PackOutput.PathProvider languageFiles;

    public ColorfulRedstoneGermanLanguageProvider(FabricPackOutput output) {
        this.languageFiles = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "lang");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput writer) {
        JsonObject lang = new JsonObject();

        for (DyeColor color : ModBlocks.supportedColors()) {
            String dustId = ModBlocks.stoneDustId(color);
            String dustName = ModLanguageEntries.germanDustName(color);
            lang.addProperty("block.colorful_redstone." + dustId, dustName);
            lang.addProperty("item.colorful_redstone." + dustId, dustName);

            String blockId = ModBlocks.stoneBlockId(color);
            String blockName = ModLanguageEntries.germanBlockName(color);
            lang.addProperty("block.colorful_redstone." + blockId, blockName);
            lang.addProperty("item.colorful_redstone." + blockId, blockName);

            String torchId = ModBlocks.stoneTorchId(color);
            String torchName = ModLanguageEntries.germanTorchName(color);
            lang.addProperty("block.colorful_redstone." + torchId, torchName);
            lang.addProperty("item.colorful_redstone." + torchId, torchName);

            String repeaterId = ModBlocks.stoneRepeaterId(color);
            String repeaterName = ModLanguageEntries.germanRepeaterName(color);
            lang.addProperty("block.colorful_redstone." + repeaterId, repeaterName);
            lang.addProperty("item.colorful_redstone." + repeaterId, repeaterName);

            String comparatorId = ModBlocks.stoneComparatorId(color);
            String comparatorName = ModLanguageEntries.germanComparatorName(color);
            lang.addProperty("block.colorful_redstone." + comparatorId, comparatorName);
            lang.addProperty("item.colorful_redstone." + comparatorId, comparatorName);
        }

        Identifier id = Identifier.fromNamespaceAndPath("colorful_redstone", "de_de");
        return DataProvider.saveStable(writer, lang, languageFiles.json(id));
    }

    @Override
    public String getName() {
        return "Colorful Redstone DE Lang";
    }
}

