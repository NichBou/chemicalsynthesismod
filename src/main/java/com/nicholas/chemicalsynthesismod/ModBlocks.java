package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.distilling.SmallStillBlock;
import com.nicholas.chemicalsynthesismod.distilling.SmallStillBlockEntity;
import com.nicholas.chemicalsynthesismod.grinding.MortarAndPestleBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ChemicalSynthesisMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ChemicalSynthesisMod.MOD_ID);

    public static final DeferredBlock<Block> MORTAR_AND_PESTLE_BLOCK = BLOCKS.registerBlock("mortar_and_pestle", MortarAndPestleBlock::new);

    // --- Block Entities
    public static final DeferredBlock<Block> SMALL_STILL_BLOCK = BLOCKS.registerBlock("small_still", SmallStillBlock::new);
    public static final Supplier<BlockEntityType<SmallStillBlockEntity>> SMALL_STILL_BLOCK_ENTITY = BLOCK_ENTITIES.register("small_still_block_entity",
            () -> new BlockEntityType<>(SmallStillBlockEntity::new, false, SMALL_STILL_BLOCK.get()));
}
