package com.nicholas.chemicalsynthesismod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ChemicalSynthesisMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, ChemicalSynthesisMod.MOD_ID);

    // --- Distilled Water ---
    public static final Supplier<FluidType> DISTILLED_WATER_FLUID_TYPE =
            FLUID_TYPES.register("distilled_water", () -> new FluidType(FluidType.Properties.create()
                    .density(1000)
                    .viscosity(1000)));

    public static final Supplier<FlowingFluid> DISTILLED_WATER_SOURCE =
            FLUIDS.register("distilled_water", () -> new BaseFlowingFluid.Source(ModFluids.distilledWaterProperties()));
    public static final Supplier<FlowingFluid> DISTILLED_WATER_FLOWING =
            FLUIDS.register("flowing_distilled_water", () -> new BaseFlowingFluid.Flowing(ModFluids.distilledWaterProperties()));

    public static final DeferredBlock<LiquidBlock> DISTILLED_WATER_BLOCK =
            ModBlocks.BLOCKS.register("distilled_water",
                    key -> new LiquidBlock(DISTILLED_WATER_SOURCE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).setId(ResourceKey.create(Registries.BLOCK, key))));

    public static final DeferredItem<BucketItem> DISTILLED_WATER_BUCKET =
            ModItems.ITEMS.register("distilled_water_bucket",
                    key -> new BucketItem(DISTILLED_WATER_SOURCE.get(),
                            new Item.Properties()
                                    .setId(ResourceKey.create(Registries.ITEM, key))
                                    .craftRemainder(Items.BUCKET)
                                    .stacksTo(1)));

    private static BaseFlowingFluid.Properties distilledWaterProperties() {
        return new BaseFlowingFluid.Properties(DISTILLED_WATER_FLUID_TYPE, DISTILLED_WATER_SOURCE, DISTILLED_WATER_FLOWING)
                .block(DISTILLED_WATER_BLOCK)
                .bucket(DISTILLED_WATER_BUCKET);
    }
}
