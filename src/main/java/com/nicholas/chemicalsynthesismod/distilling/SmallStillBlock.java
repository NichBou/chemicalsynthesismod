package com.nicholas.chemicalsynthesismod.distilling;

import com.mojang.serialization.MapCodec;
import com.nicholas.chemicalsynthesismod.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class SmallStillBlock extends AbstractFurnaceBlock {
    public static final MapCodec<SmallStillBlock> CODEC = simpleCodec(SmallStillBlock::new);

    public SmallStillBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected @NonNull MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void openContainer(@NonNull Level level, @NonNull BlockPos pos, @NonNull Player player) {
        BlockEntity blockentity = level.getBlockEntity(pos);
        if (blockentity instanceof SmallStillBlockEntity) {
            player.openMenu((MenuProvider)blockentity);
        }
    }

    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos blockPos, @NonNull BlockState blockState) {
        return new SmallStillBlockEntity(blockPos, blockState);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(@NonNull Level level, @NonNull BlockState blockState, @NonNull BlockEntityType<T> blockEntityType) {
        return level instanceof ServerLevel serverLevel
                ? createTickerHelper(blockEntityType, ModBlocks.SMALL_STILL_BLOCK_ENTITY.get(),
                    (lvl, pos, state, entity) -> SmallStillBlockEntity.serverTick(serverLevel, pos, state, entity))
                : null;
    }
}
