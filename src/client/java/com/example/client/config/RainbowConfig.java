package com.example.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class RainbowConfig {
private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "rainbow_client.json");

public static RainbowConfig INSTANCE = new RainbowConfig();

// General Settings
public boolean modEnabled = true;

// RainbowTAB
public boolean tabEnabled = true;
public boolean chatPrefixEnabled = false;
public boolean useAsPrefix = true;
public boolean rainbowNickname = false;
public boolean boldPrefix = true;
public String customText = "[ENDWARRIORS] ";
public int animationSpeed = 3000;
public int colorMode = 0; // 0 = Smooth Rainbow, 1 = Custom Gradient, 2 = Static
public int primaryColor = 0x9B59B6;
public int secondaryColor = 0x3498DB;

// Chat Customization
public boolean chatGradientEnabled = false;
public boolean chatGrayNick = true;

// Combat Visuals
public boolean rainbowCrits = true;
public int critParticleCount = 1;
public int critColorMode = 0;

// GUI Animations
public boolean guiAnimations = true;
public float guiAnimSpeed = 1.0f;

// Cosmetics
public boolean chinaHatEnabled = true;
public boolean crownEnabled = false;
public int hatColor = 0x8C8C94;
public float hatAlpha = 0.55f;

public static void load() {
    if (CONFIG_FILE.exists()) {
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            RainbowConfig loaded = GSON.fromJson(reader, RainbowConfig.class);
            if (loaded != null) {
                INSTANCE = loaded;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    } else {
        save();
    }
}

public static void save() {
    try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
        GSON.toJson(INSTANCE, writer);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

public static void reset() {
    INSTANCE = new RainbowConfig();
    save();
}
}
