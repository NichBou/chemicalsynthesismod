package com.nicholas.chemicalsynthesismod.grinding;

import com.nicholas.chemicalsynthesismod.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public record GrindingRecipe(Ingredient inputItem, ItemStack output) implements Recipe<GrindingRecipeInput> {
    @Override
    public boolean matches(GrindingRecipeInput input, @NonNull Level level) {
        return this.inputItem.test(input.stack());
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull GrindingRecipeInput input, HolderLookup.@NonNull Provider provider) {
        return this.output.copy();
    }

    @Override
    public @NonNull RecipeSerializer<? extends Recipe<GrindingRecipeInput>> getSerializer() {
        return ModRecipes.GRINDING_RECIPE_SERIALIZER.get();
    }

    @Override
    public @NonNull RecipeType<? extends Recipe<GrindingRecipeInput>> getType() {
        return ModRecipes.GRINDING_RECIPE_TYPE.get();
    }

    @Override
    public @NonNull PlacementInfo placementInfo() {
        return PlacementInfo.create(inputItem);
    }

    @Override
    public @NonNull RecipeBookCategory recipeBookCategory() {
        return ModRecipes.GRINDING_RECIPE_CATEGORY.get();
    }

    public Ingredient getInputItem() {
        return this.inputItem;
    }

    public ItemStack getResult() {
        return this.output;
    }
}
