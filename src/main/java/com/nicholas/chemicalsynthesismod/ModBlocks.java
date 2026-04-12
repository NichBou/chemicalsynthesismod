package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.distilling.SmallStillBlock;
import com.nicholas.chemicalsynthesismod.grinding.MortarAndPestleBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ChemicalSynthesisMod.MOD_ID);

    public static final DeferredBlock<Block> MORTAR_AND_PESTLE_BLOCK = BLOCKS.registerBlock("mortar_and_pestle", MortarAndPestleBlock::new);
    public static final DeferredBlock<Block> SMALL_STILL_BLOCK = BLOCKS.registerBlock("small_still", SmallStillBlock::new);
}
