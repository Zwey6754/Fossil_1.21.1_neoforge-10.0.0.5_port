package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.inventory.AnalyzerMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class AnalyzerRecipeBuilder extends MultiOutputAndSlotsRecipeBuilder<AnalyzerRecipeBuilder> {
    public AnalyzerRecipeBuilder(String modId, ItemLike itemInput, int duration) {
        super(modId, itemInput, duration);
    }

    public AnalyzerRecipeBuilder(String modId, ItemLike itemInput) {
        this(modId, itemInput, AnalyzerMenu.DEFAULT_DURATION);
    }

    public AnalyzerRecipeBuilder(String modId, TagKey<Item> tagInput, int duration) {
        super(modId, tagInput, duration);
    }

    public AnalyzerRecipeBuilder(String modId, TagKey<Item> tagInput) {
        this(modId, tagInput, AnalyzerMenu.DEFAULT_DURATION);
    }

    @Override
    public void save(@NotNull RecipeOutput output, @NotNull ResourceLocation recipeId) {
        output.accept(recipeId, new AnalyzerRecipe(buildIngredient(), buildOutputs(), duration), null);
    }

    @Override
    protected ResourceLocation getDefaultRecipeId() {
        if (itemInput != null) {
            return ResourceLocation.fromNamespaceAndPath(modId, "analyzer/" + BuiltInRegistries.ITEM.getKey(itemInput.asItem()).getPath());
        } else if (tagInput != null) {
            return ResourceLocation.fromNamespaceAndPath(modId, "analyzer/" + tagInput.location().getPath());
        }
        return BuiltInRegistries.ITEM.getKey(Items.ENDER_PEARL);
    }

}
