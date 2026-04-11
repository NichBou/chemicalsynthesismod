package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.grinding.GrindingRecipe;
import com.nicholas.chemicalsynthesismod.grinding.GrindingRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModRecipes {
    public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES =
            DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, ChemicalSynthesisMod.MOD_ID);

    public static final Supplier<RecipeBookCategory> GRINDING_RECIPE_CATEGORY = RECIPE_BOOK_CATEGORIES.register("grinding", RecipeBookCategory::new);


    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ChemicalSynthesisMod.MOD_ID);

    public static final Supplier<RecipeSerializer<GrindingRecipe>> GRINDING_RECIPE_SERIALIZER =
            RECIPE_SERIALIZERS.register("grinding", GrindingRecipeSerializer::new);


    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ChemicalSynthesisMod.MOD_ID);

    public static final Supplier<RecipeType<GrindingRecipe>> GRINDING_RECIPE_TYPE = RECIPE_TYPES.register("grinding", RecipeType::simple);
}
