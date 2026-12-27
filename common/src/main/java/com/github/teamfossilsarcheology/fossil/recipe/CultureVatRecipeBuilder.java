package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.inventory.CultureVatMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class CultureVatRecipeBuilder extends WithFuelRecipeBuilder {
    public CultureVatRecipeBuilder(String modId, ItemLike itemInput, ItemLike itemOutput) {
        this(modId, itemInput, itemOutput, CultureVatMenu.DEFAULT_DURATION);
    }

    public CultureVatRecipeBuilder(String modId, ItemLike itemInput, ItemLike itemOutput, int duration) {
        super(modId, itemInput, null, itemOutput, duration);
    }

    @Override
    public void save(@NotNull RecipeOutput output, @NotNull ResourceLocation recipeId) {
        output.accept(recipeId, new CultureVatRecipe(Ingredient.of(itemInput), Ingredient.EMPTY, new ItemStack(itemOutput), duration), null);
    }

    @Override
    protected ResourceLocation getDefaultRecipeId() {
        return ResourceLocation.fromNamespaceAndPath(modId, "culture_vat/" + BuiltInRegistries.ITEM.getKey(itemInput.asItem()).getPath());
    }
}
