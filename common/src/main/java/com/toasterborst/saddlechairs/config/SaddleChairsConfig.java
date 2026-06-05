package com.toasterborst.saddlechairs.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.toasterborst.saddlechairs.SaddleChairsConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SaddleChairsConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enableResourcePackServer = true;
    public int resourcePackPort = -1;
    public String chairItem = "minecraft:saddle";
    public String fallbackDisplayItem = "minecraft:leather";

    public Item getChairItem() {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(chairItem));
        return item != null ? item : Items.SADDLE;
    }

    public Item getFallbackDisplayItem() {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(fallbackDisplayItem));
        return item != null ? item : Items.LEATHER;
    }

    public static SaddleChairsConfig load(Path configDir) {
        Path file = configDir.resolve("saddlechairs.json");
        if (Files.exists(file)) {
            try {
                String json = Files.readString(file);
                SaddleChairsConfig config = GSON.fromJson(json, SaddleChairsConfig.class);
                if (config != null) return config;
            } catch (IOException e) {
                SaddleChairsConstants.LOGGER.error("Failed to read config, using defaults", e);
            }
        }

        SaddleChairsConfig config = new SaddleChairsConfig();
        config.save(configDir);
        return config;
    }

    public void save(Path configDir) {
        Path file = configDir.resolve("saddlechairs.json");
        try {
            Files.createDirectories(configDir);
            Files.writeString(file, GSON.toJson(this));
        } catch (IOException e) {
            SaddleChairsConstants.LOGGER.error("Failed to save config", e);
        }
    }
}
