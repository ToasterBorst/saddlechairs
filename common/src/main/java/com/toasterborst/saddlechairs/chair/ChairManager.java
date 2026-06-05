package com.toasterborst.saddlechairs.chair;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.toasterborst.saddlechairs.SaddleChairsConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChairManager extends SavedData {

    private static ChairManager INSTANCE;

    private final Map<ChairKey, ChairData> chairs = new HashMap<>();
    private final Map<UUID, ChairKey> activeSeats = new HashMap<>();

    private static final Codec<ChairEntry> ENTRY_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(ChairEntry::dimension),
                    BlockPos.CODEC.fieldOf("pos").forGetter(ChairEntry::pos),
                    UUIDUtil.CODEC.fieldOf("display").forGetter(ChairEntry::displayUuid)
            ).apply(instance, ChairEntry::new)
    );

    public static final Codec<ChairManager> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ENTRY_CODEC.listOf().fieldOf("chairs").forGetter(ChairManager::toEntries)
            ).apply(instance, ChairManager::fromEntries)
    );

    public static final SavedDataType<ChairManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SaddleChairsConstants.MOD_ID, "chairs"),
            ChairManager::new,
            CODEC,
            null
    );

    public ChairManager() {
    }

    private List<ChairEntry> toEntries() {
        List<ChairEntry> entries = new ArrayList<>();
        for (var entry : chairs.entrySet()) {
            entries.add(new ChairEntry(
                    entry.getKey().dimension(),
                    entry.getKey().pos(),
                    entry.getValue().displayEntityUuid
            ));
        }
        return entries;
    }

    private static ChairManager fromEntries(List<ChairEntry> entries) {
        ChairManager manager = new ChairManager();
        for (ChairEntry entry : entries) {
            manager.chairs.put(
                    new ChairKey(entry.dimension, entry.pos),
                    new ChairData(entry.displayUuid, false)
            );
        }
        return manager;
    }

    public static void init(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        INSTANCE = overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void shutdown() {
        INSTANCE = null;
    }

    public static ChairManager instance() {
        if (INSTANCE == null) {
            throw new IllegalStateException("ChairManager not initialized");
        }
        return INSTANCE;
    }

    @Nullable
    public static ChairManager instanceOrNull() {
        return INSTANCE;
    }

    public boolean isChair(ResourceKey<Level> dimension, BlockPos pos) {
        return chairs.containsKey(new ChairKey(dimension, pos.immutable()));
    }

    public boolean isOccupied(ResourceKey<Level> dimension, BlockPos pos) {
        ChairData data = chairs.get(new ChairKey(dimension, pos.immutable()));
        return data != null && data.occupied;
    }

    public void setOccupied(ResourceKey<Level> dimension, BlockPos pos, boolean occupied) {
        ChairData data = chairs.get(new ChairKey(dimension, pos.immutable()));
        if (data != null) {
            data.occupied = occupied;
            setDirty();
        }
    }

    public void addChair(ResourceKey<Level> dimension, BlockPos pos, UUID displayEntityUuid) {
        chairs.put(new ChairKey(dimension, pos.immutable()), new ChairData(displayEntityUuid, false));
        setDirty();
    }

    @Nullable
    public ChairData removeChair(ResourceKey<Level> dimension, BlockPos pos) {
        ChairData removed = chairs.remove(new ChairKey(dimension, pos.immutable()));
        if (removed != null) {
            setDirty();
        }
        return removed;
    }

    public int getChairCount() {
        return chairs.size();
    }

    public void trackSeat(UUID seatEntityUuid, ResourceKey<Level> dimension, BlockPos pos) {
        activeSeats.put(seatEntityUuid, new ChairKey(dimension, pos.immutable()));
    }

    public void ejectSeat(ResourceKey<Level> dimension, BlockPos pos, MinecraftServer server) {
        ChairKey target = new ChairKey(dimension, pos.immutable());
        Iterator<Map.Entry<UUID, ChairKey>> it = activeSeats.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ChairKey> entry = it.next();
            if (entry.getValue().equals(target)) {
                ServerLevel level = server.getLevel(dimension);
                if (level != null) {
                    net.minecraft.world.entity.Entity seatEntity = level.getEntity(entry.getKey());
                    if (seatEntity != null && !seatEntity.isRemoved()) {
                        seatEntity.ejectPassengers();
                        seatEntity.discard();
                    }
                }
                it.remove();
                break;
            }
        }
    }

    public void tickActiveSeats(MinecraftServer server) {
        if (activeSeats.isEmpty()) return;

        Iterator<Map.Entry<UUID, ChairKey>> it = activeSeats.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ChairKey> entry = it.next();
            UUID seatUuid = entry.getKey();
            ChairKey key = entry.getValue();

            ServerLevel level = server.getLevel(key.dimension());
            if (level == null) {
                it.remove();
                continue;
            }

            net.minecraft.world.entity.Entity seatEntity = level.getEntity(seatUuid);
            if (seatEntity == null || seatEntity.isRemoved() || seatEntity.getPassengers().isEmpty()) {
                setOccupied(key.dimension(), key.pos(), false);
                if (seatEntity != null && !seatEntity.isRemoved()) {
                    seatEntity.discard();
                }
                it.remove();
            }
        }
    }

    public record ChairKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    public static class ChairData {
        public final UUID displayEntityUuid;
        public boolean occupied;

        public ChairData(UUID displayEntityUuid, boolean occupied) {
            this.displayEntityUuid = displayEntityUuid;
            this.occupied = occupied;
        }
    }

    private record ChairEntry(ResourceKey<Level> dimension, BlockPos pos, UUID displayUuid) {
    }
}
