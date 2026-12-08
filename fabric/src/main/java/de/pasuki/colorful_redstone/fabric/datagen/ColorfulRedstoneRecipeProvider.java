package de.pasuki.colorful_redstone.fabric.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import de.pasuki.colorful_redstone.ColorfulRedstone;
import de.pasuki.colorful_redstone.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ColorfulRedstoneRecipeProvider implements DataProvider {
    private final PackOutput.PathProvider recipes;
    private final PackOutput.PathProvider unlocks;

    public ColorfulRedstoneRecipeProvider(FabricDataOutput output) {
        this.recipes = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
        this.unlocks = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancement/recipes/redstone");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput writer) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        for (DyeColor color : ModBlocks.supportedColors()) {
            String dustId = ModBlocks.stoneDustId(color);
            String blockId = ModBlocks.stoneBlockId(color);
            String torchId = ModBlocks.stoneTorchId(color);
            String repeaterId = ModBlocks.stoneRepeaterId(color);
            String comparatorId = ModBlocks.stoneComparatorId(color);

            futures.add(writeDustFromDyeRecipe(writer, color, dustId));
            futures.add(writeVanillaDustFromColoredDustRecipe(writer, dustId));
            futures.add(writeBlockFromDustRecipe(writer, dustId, blockId));
            futures.add(writeDustFromBlockRecipe(writer, dustId, blockId));
            futures.add(writeTorchFromDustRecipe(writer, dustId, torchId));
            futures.add(writeColoredRepeaterRecipe(writer, torchId, repeaterId));
            futures.add(writeColoredComparatorRecipe(writer, torchId, comparatorId));

            String mod = ColorfulRedstone.MOD_ID + ":";
            futures.add(writeUnlock(writer, dustId + "_from_redstone_and_" + color.getName() + "_dye", "minecraft:redstone"));
            futures.add(writeUnlock(writer, "redstone_from_" + dustId, mod + dustId));
            futures.add(writeUnlock(writer, blockId + "_from_" + dustId, mod + dustId));
            futures.add(writeUnlock(writer, dustId + "_from_" + blockId, mod + blockId));
            futures.add(writeUnlock(writer, torchId + "_from_" + dustId, mod + dustId));
            futures.add(writeUnlock(writer, repeaterId + "_from_vanilla_shaped", mod + torchId));
            futures.add(writeUnlock(writer, comparatorId + "_from_vanilla_shaped", mod + torchId));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    @Override
    public String getName() {
        return "Colorful Redstone Recipes";
    }

    private CompletableFuture<?> writeDustFromDyeRecipe(CachedOutput writer, DyeColor color, String dustId) {
        String recipeName = dustId + "_from_redstone_and_" + color.getName() + "_dye";

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "redstone");

        JsonArray pattern = new JsonArray();
        pattern.add("RRR");
        pattern.add("RXR");
        pattern.add("RRR");
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        JsonObject redstone = new JsonObject();
        redstone.addProperty("item", "minecraft:redstone");
        key.add("R", redstone);

        JsonObject dye = new JsonObject();
        dye.addProperty("item", toDyeItemId(color));
        key.add("X", dye);
        recipe.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + dustId);
        result.addProperty("count", 8);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeVanillaDustFromColoredDustRecipe(CachedOutput writer, String dustId) {
        String recipeName = "redstone_from_" + dustId;

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "redstone");

        JsonArray ingredients = new JsonArray();
        JsonObject coloredDust = new JsonObject();
        coloredDust.addProperty("item", ColorfulRedstone.MOD_ID + ":" + dustId);
        ingredients.add(coloredDust);
        recipe.add("ingredients", ingredients);

        JsonObject result = new JsonObject();
        result.addProperty("id", "minecraft:redstone");
        result.addProperty("count", 1);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeBlockFromDustRecipe(CachedOutput writer, String dustId, String blockId) {
        String recipeName = blockId + "_from_" + dustId;

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "redstone");

        JsonArray pattern = new JsonArray();
        pattern.add("###");
        pattern.add("###");
        pattern.add("###");
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        JsonObject hash = new JsonObject();
        hash.addProperty("item", ColorfulRedstone.MOD_ID + ":" + dustId);
        key.add("#", hash);
        recipe.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + blockId);
        result.addProperty("count", 1);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeDustFromBlockRecipe(CachedOutput writer, String dustId, String blockId) {
        String recipeName = dustId + "_from_" + blockId;

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "redstone");

        JsonArray ingredients = new JsonArray();
        JsonObject block = new JsonObject();
        block.addProperty("item", ColorfulRedstone.MOD_ID + ":" + blockId);
        ingredients.add(block);
        recipe.add("ingredients", ingredients);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + dustId);
        result.addProperty("count", 9);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeTorchFromDustRecipe(CachedOutput writer, String dustId, String torchId) {
        String recipeName = torchId + "_from_" + dustId;

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "redstone");

        JsonArray pattern = new JsonArray();
        pattern.add("R");
        pattern.add("#");
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        JsonObject r = new JsonObject();
        r.addProperty("item", ColorfulRedstone.MOD_ID + ":" + dustId);
        key.add("R", r);

        JsonObject hash = new JsonObject();
        hash.addProperty("item", "minecraft:stick");
        key.add("#", hash);
        recipe.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + torchId);
        result.addProperty("count", 1);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeColoredRepeaterRecipe(CachedOutput writer, String torchId, String repeaterId) {
        String recipeName = repeaterId + "_from_vanilla_shaped";

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "redstone");

        JsonArray pattern = new JsonArray();
        pattern.add("   ");
        pattern.add("TRT");
        pattern.add("SSS");
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        JsonObject t = new JsonObject();
        t.addProperty("item", ColorfulRedstone.MOD_ID + ":" + torchId);
        key.add("T", t);

        JsonObject r = new JsonObject();
        r.addProperty("item", "minecraft:redstone");
        key.add("R", r);

        JsonObject s = new JsonObject();
        s.addProperty("item", "minecraft:stone");
        key.add("S", s);

        recipe.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + repeaterId);
        result.addProperty("count", 1);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    private CompletableFuture<?> writeColoredComparatorRecipe(CachedOutput writer, String torchId, String comparatorId) {
        String recipeName = comparatorId + "_from_vanilla_shaped";

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "redstone");

        JsonArray pattern = new JsonArray();
        pattern.add(" T ");
        pattern.add("TQT");
        pattern.add("SSS");
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        JsonObject t = new JsonObject();
        t.addProperty("item", ColorfulRedstone.MOD_ID + ":" + torchId);
        key.add("T", t);

        JsonObject q = new JsonObject();
        q.addProperty("item", "minecraft:quartz");
        key.add("Q", q);

        JsonObject s = new JsonObject();
        s.addProperty("item", "minecraft:stone");
        key.add("S", s);

        recipe.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", ColorfulRedstone.MOD_ID + ":" + comparatorId);
        result.addProperty("count", 1);
        recipe.add("result", result);

        return DataProvider.saveStable(writer, recipe, recipes.json(ColorfulRedstone.id(recipeName)));
    }

    /** Shows the recipe in the recipe book once the player holds its key ingredient. */
    private CompletableFuture<?> writeUnlock(CachedOutput writer, String recipeName, String ingredient) {
        String recipeId = ColorfulRedstone.MOD_ID + ":" + recipeName;

        JsonObject items = new JsonObject();
        items.addProperty("items", ingredient);
        JsonArray itemList = new JsonArray();
        itemList.add(items);
        JsonObject inventoryConditions = new JsonObject();
        inventoryConditions.add("items", itemList);
        JsonObject hasIngredient = new JsonObject();
        hasIngredient.addProperty("trigger", "minecraft:inventory_changed");
        hasIngredient.add("conditions", inventoryConditions);

        JsonObject recipeConditions = new JsonObject();
        recipeConditions.addProperty("recipe", recipeId);
        JsonObject hasRecipe = new JsonObject();
        hasRecipe.addProperty("trigger", "minecraft:recipe_unlocked");
        hasRecipe.add("conditions", recipeConditions);

        JsonObject criteria = new JsonObject();
        criteria.add("has_ingredient", hasIngredient);
        criteria.add("has_the_recipe", hasRecipe);

        JsonArray anyOf = new JsonArray();
        anyOf.add("has_the_recipe");
        anyOf.add("has_ingredient");
        JsonArray requirements = new JsonArray();
        requirements.add(anyOf);

        JsonArray recipeList = new JsonArray();
        recipeList.add(recipeId);
        JsonObject rewards = new JsonObject();
        rewards.add("recipes", recipeList);

        JsonObject advancement = new JsonObject();
        advancement.addProperty("parent", "minecraft:recipes/root");
        advancement.add("criteria", criteria);
        advancement.add("requirements", requirements);
        advancement.add("rewards", rewards);

        return DataProvider.saveStable(writer, advancement, unlocks.json(ColorfulRedstone.id(recipeName)));
    }

    private static String toDyeItemId(DyeColor color) {
        return "minecraft:" + color.getName() + "_dye";
    }
}



