package com.toasterborst.saddlechairs.util;

import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.UUID;

public final class SaddleDisplayUtil {

    private static final Identifier CHAIR_ITEM_MODEL = Identifier.fromNamespaceAndPath("saddlechairs", "saddle_chair");

    private static boolean useCustomModel = true;
    private static Item fallbackItem = Items.LEATHER;

    private SaddleDisplayUtil() {
    }

    public static void setUseCustomModel(boolean enabled) {
        useCustomModel = enabled;
    }

    public static void setFallbackItem(Item item) {
        fallbackItem = item;
    }

    public static UUID spawnSaddleDisplay(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Display.ItemDisplay display = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        display.setPos(x, y, z);

        if (useCustomModel) {
            ItemStack saddle = new ItemStack(Items.SADDLE);
            saddle.set(DataComponents.ITEM_MODEL, CHAIR_ITEM_MODEL);
            display.setItemStack(saddle);
            display.setItemTransform(ItemDisplayContext.FIXED);

            Transformation transformation = new Transformation(
                    new Vector3f(0.0f, 0.0f, -0.56f),
                    new Quaternionf(),
                    new Vector3f(1.0f, 1.0f, 3.30f),
                    new Quaternionf()
            );
            display.setTransformation(transformation);
        } else {
            ItemStack displayItem = new ItemStack(fallbackItem);
            display.setItemStack(displayItem);
            display.setItemTransform(ItemDisplayContext.FIXED);

            float angle = (float) Math.toRadians(-90);
            Transformation transformation = new Transformation(
                    new Vector3f(0.0f, 0.01f, 0.0f),
                    new Quaternionf().rotateX(angle),
                    new Vector3f(1.05f, 1.05f, 1.05f),
                    new Quaternionf()
            );
            display.setTransformation(transformation);
        }

        display.setYRot(getBlockYaw(state));

        level.addFreshEntity(display);
        return display.getUUID();
    }

    public static void removeSaddleDisplay(ServerLevel level, UUID displayUuid) {
        var entity = level.getEntity(displayUuid);
        if (entity != null) {
            entity.discard();
        }
    }

    private static float getBlockYaw(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot();
        }
        return 0f;
    }
}
