package com.nicholas.chemicalsynthesismod.grinding;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.NonNull;

public class GrindingRecipeSerializer implements RecipeSerializer<GrindingRecipe> {
    public static final MapCodec<GrindingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(GrindingRecipe::getInputItem),
            ItemStack.CODEC.fieldOf("result").forGetter(GrindingRecipe::getResult)
    ).apply(inst, GrindingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, GrindingRecipe::getInputItem,
                    ItemStack.STREAM_CODEC, GrindingRecipe::getResult,
                    GrindingRecipe::new
            );

    @Override
    public @NonNull MapCodec<GrindingRecipe> codec() {
        return CODEC;
    }

    @Override
    public @NonNull StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
