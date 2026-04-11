package com.nicholas.chemicalsynthesismod.grinding;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jspecify.annotations.NonNull;

public record GrindingRecipeInput(ItemStack stack) implements RecipeInput {
    @Override
    public @NonNull ItemStack getItem(int slot) {
        if (slot != 0) throw new IllegalArgumentException("No item for index " + slot);

        return stack;
    }

    @Override
    public int size() {
        return 1;
    }
}
