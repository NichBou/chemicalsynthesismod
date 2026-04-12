package com.nicholas.chemicalsynthesismod.distilling;

import com.nicholas.chemicalsynthesismod.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class SmallStillBlockEntity extends AbstractFurnaceBlockEntity {
    public SmallStillBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.SMALL_STILL_BLOCK_ENTITY.get(), pos, blockState, RecipeType.SMELTING);
    }

    @Override
    protected @NonNull Component getDefaultName() {
        return Component.translatable("block.chemicalsynthesismod.small_still");
    }

    @Override
    protected @NonNull AbstractContainerMenu createMenu(int id, @NonNull Inventory player) {
        return new DistillationMenu(id, player, this, this.dataAccess);
    }
}
