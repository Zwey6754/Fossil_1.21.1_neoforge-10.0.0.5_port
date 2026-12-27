package com.github.teamfossilsarcheology.fossil.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Data driven fuel for a machine. Defines which items can be used as fuel and how long they burn
 * <p>
 * Not a real recipe just using the vanilla recipe loader
 *
 * @see ModRecipes#getFuelDuration(Level, RecipeType, ItemStack)
 */
public class MachineFuel implements Recipe<RecipeInput> {
    private final Ingredient fuel;
    private final int duration;
    private final Serializer serializer;

    protected MachineFuel(Ingredient fuel, int duration, Serializer serializer) {
        this.fuel = fuel;
        this.duration = duration;
        this.serializer = serializer;
    }

    @Override
    public boolean matches(RecipeInput container, @NotNull Level level) {
        return fuel.test(container.getItem(0));
    }

    @Override
    public @NotNull ItemStack assemble(RecipeInput container, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, fuel);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return serializer;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return serializer.type.get();
    }

    public Ingredient getFuel() {
        return fuel;
    }

    public int getDuration() {
        return duration;
    }

    public static class Serializer implements RecipeSerializer<MachineFuel> {
        private final Supplier<RecipeType<MachineFuel>> type;

        public Serializer(Supplier<RecipeType<MachineFuel>> type) {
            this.type = type;
        }

        @Override
        public @NotNull MapCodec<MachineFuel> codec() {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC.fieldOf("fuel").forGetter(MachineFuel::getFuel),
                    Codec.INT.fieldOf("duration").forGetter(MachineFuel::getDuration)
            ).apply(instance, (fuel, duration) -> new MachineFuel(fuel, duration, this)));
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, MachineFuel> streamCodec() {
            return StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, MachineFuel::getFuel,
                    ByteBufCodecs.VAR_INT, MachineFuel::getDuration,
                    (fuel, duration) -> new MachineFuel(fuel, duration, this)
            );
        }
    }
}
