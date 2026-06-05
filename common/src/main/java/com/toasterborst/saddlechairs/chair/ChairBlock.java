package com.toasterborst.saddlechairs.chair;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

public final class ChairBlock {

    private ChairBlock() {
    }

    public static boolean isValidChairBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof StairBlock) {
            return state.getValue(BlockStateProperties.HALF) == Half.BOTTOM;
        }
        if (state.getBlock() instanceof SlabBlock) {
            SlabType type = state.getValue(BlockStateProperties.SLAB_TYPE);
            return type == SlabType.BOTTOM;
        }
        return false;
    }

    public static double getSeatHeight(BlockState state) {
        if (state.getBlock() instanceof StairBlock) {
            return 0.6;
        }
        if (state.getBlock() instanceof SlabBlock) {
            return 0.6;
        }
        return 0.6;
    }
}
