package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.inventory.SifterMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class SifterRecipeBuilder extends MultiOutputAndSlotsRecipeBuilder<SifterRecipeBuilder> {
    public SifterRecipeBuilder(String modId, ItemLike itemInput, int duration) {
        super(modId, itemInput, duration);
    }
    public SifterRecipeBuilder(String modId, ItemLike itemInput) {
        this(modId, itemInput, SifterMenu.DEFAULT_DURATION);
    }

    public SifterRecipeBuilder(String modId, TagKey<Item> tagInput, int duration) {
        super(modId, tagInput, duration);
    }

    public SifterRecipeBuilder(String modId, TagKey<Item> tagInput) {
        this(modId, tagInput, SifterMenu.DEFAULT_DURATION);
    }

    @Override
    public void save(@NotNull RecipeOutput output, @NotNull ResourceLocation recipeId) {
        output.accept(recipeId, new SifterRecipe(buildIngredient(), buildOutputs(), duration), null);
    }

    @Override
    protected ResourceLocation getDefaultRecipeId() {
        if (itemInput != null) {
            return ResourceLocation.fromNamespaceAndPath(modId, "sifter/" + BuiltInRegistries.ITEM.getKey(itemInput.asItem()).getPath());
        } else if (tagInput != null) {
            return ResourceLocation.fromNamespaceAndPath(modId, "sifter/" + tagInput.location().getPath());
        }
        return BuiltInRegistries.ITEM.getKey(Items.ENDER_PEARL);
    }

}
