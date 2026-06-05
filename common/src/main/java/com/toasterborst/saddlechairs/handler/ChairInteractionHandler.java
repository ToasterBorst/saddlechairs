package com.toasterborst.saddlechairs.handler;

import com.toasterborst.saddlechairs.chair.ChairBlock;
import com.toasterborst.saddlechairs.chair.ChairManager;
import com.toasterborst.saddlechairs.util.SaddleDisplayUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

public final class ChairInteractionHandler {

    private static Item chairItem = Items.SADDLE;

    private ChairInteractionHandler() {
    }

    public static void setChairItem(Item item) {
        chairItem = item;
    }

    public static Item getChairItem() {
        return chairItem;
    }

    public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.isShiftKeyDown()) return InteractionResult.PASS;

        BlockPos pos = hitResult.getBlockPos();

        if (level.isClientSide()) {
            ChairManager manager = ChairManager.instanceOrNull();
            if (manager != null && manager.isChair(level.dimension(), pos)) {
                return InteractionResult.CONSUME;
            }
            if (ChairBlock.isValidChairBlock(level, pos) && player.getItemInHand(hand).is(chairItem)) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }

        ResourceKey<Level> dimension = level.dimension();
        ChairManager manager = ChairManager.instanceOrNull();
        if (manager == null) return InteractionResult.PASS;

        if (manager.isChair(dimension, pos)) {
            return sitDown(player, (ServerLevel) level, dimension, pos, manager);
        }

        if (ChairBlock.isValidChairBlock(level, pos)) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(chairItem)) {
                return placeChair(player, (ServerLevel) level, dimension, pos, manager, held);
            }
        }

        return InteractionResult.PASS;
    }

    private static InteractionResult placeChair(Player player, ServerLevel level, ResourceKey<Level> dimension, BlockPos pos, ChairManager manager, ItemStack saddleStack) {
        UUID displayUuid = SaddleDisplayUtil.spawnSaddleDisplay(level, pos);
        manager.addChair(dimension, pos, displayUuid);

        if (!player.getAbilities().instabuild) {
            saddleStack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult sitDown(Player player, ServerLevel level, ResourceKey<Level> dimension, BlockPos pos, ChairManager manager) {
        if (manager.isOccupied(dimension, pos)) return InteractionResult.PASS;
        if (player.isPassenger()) return InteractionResult.PASS;

        BlockState state = level.getBlockState(pos);
        double seatHeight = ChairBlock.getSeatHeight(state);

        Interaction seat = new Interaction(EntityType.INTERACTION, level);
        seat.setPos(pos.getX() + 0.5, pos.getY() + seatHeight, pos.getZ() + 0.5);
        level.addFreshEntity(seat);

        player.startRiding(seat);
        manager.setOccupied(dimension, pos, true);
        manager.trackSeat(seat.getUUID(), dimension, pos);

        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            float yaw = state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot();
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
        }

        return InteractionResult.CONSUME;
    }

    public static void onBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (level.isClientSide()) return;

        ResourceKey<Level> dimension = level.dimension();
        ChairManager manager = ChairManager.instanceOrNull();
        if (manager == null) return;
        if (!manager.isChair(dimension, pos)) return;

        manager.ejectSeat(dimension, pos, level.getServer());

        ChairManager.ChairData data = manager.removeChair(dimension, pos);
        if (data == null) return;

        ServerLevel serverLevel = (ServerLevel) level;
        SaddleDisplayUtil.removeSaddleDisplay(serverLevel, data.displayEntityUuid);

        net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                serverLevel,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                new ItemStack(chairItem)
        );
        serverLevel.addFreshEntity(drop);
    }
}
