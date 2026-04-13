package com.nicholas.chemicalsynthesismod.distilling;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.NonNull;

public class DistillationRecipeSerializer implements RecipeSerializer<DistillationRecipe> {
    public static final MapCodec<DistillationRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(DistillationRecipe::inputItem),
            ItemStack.CODEC.fieldOf("result").forGetter(DistillationRecipe::output),
            Codec.INT.fieldOf("distillationTime").orElse(200).forGetter(DistillationRecipe::distillationTime)
    ).apply(inst, DistillationRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DistillationRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, DistillationRecipe::inputItem,
                    ItemStack.STREAM_CODEC, DistillationRecipe::output,
                    ByteBufCodecs.INT, DistillationRecipe::distillationTime,
                    DistillationRecipe::new);

    @Override
    public @NonNull MapCodec<DistillationRecipe> codec() {
        return CODEC;
    }

    @Override
    public @NonNull StreamCodec<RegistryFriendlyByteBuf, DistillationRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
