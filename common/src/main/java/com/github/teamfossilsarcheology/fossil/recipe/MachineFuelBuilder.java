package com.github.teamfossilsarcheology.fossil.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class MachineFuelBuilder {
    private final String modId;
    private final String folder;
    private final MachineFuel.Serializer serializer;
    private final ItemLike fuel;
    private final int duration;

    private MachineFuelBuilder(String modId, String folder, MachineFuel.Serializer serializer, ItemLike fuel, int duration) {
        this.modId = modId;
        this.folder = folder;
        this.serializer = serializer;
        this.fuel = fuel;
        this.duration = duration;
    }

    public static MachineFuelBuilder cultureVat(String modId, ItemLike fuel, int duration) {
        return new MachineFuelBuilder(modId, "culture_vat_fuel", ModRecipes.CULTURE_VAT_FUEL_SERIALIZER.get(), fuel, duration);
    }

    public static MachineFuelBuilder worktable(String modId, ItemLike fuel, int duration) {
        return new MachineFuelBuilder(modId, "worktable_fuel", ModRecipes.WORKTABLE_FUEL_SERIALIZER.get(), fuel, duration);
    }

    public void save(@NotNull RecipeOutput output) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, folder + "/" + BuiltInRegistries.ITEM.getKey(fuel.asItem()).getPath());
        output.accept(id, new MachineFuel(Ingredient.of(fuel), duration, serializer), null);
    }
}
