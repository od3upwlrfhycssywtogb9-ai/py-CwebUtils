package com.yourname.cwebplacement;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("cwebplacement.json");

    private static ModConfig instance;

    public boolean cobwebPlacementEnabled = true;
    public boolean noItemSwitchCooldownEnabled = false;
    public boolean noAirMiningPenaltyEnabled = false;
    public boolean waterPlacementEnabled = false;
    public boolean noCobwebSlowEnabled = false;

    public static ModConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                instance = GSON.fromJson(json, ModConfig.class);
                return;
            } catch (IOException e) {
                CwebPlacement.LOGGER.error("[CwebPlacement] Failed to read config, using defaults", e);
            }
        }
        instance = new ModConfig();
    }

    public static void save() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Failed to save config", e);
        }
    }
}