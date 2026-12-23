package de.walli.essentials;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tkowessentials.json");
    public static Config INSTANCE = load();

    public boolean enabled = true;
    public boolean dropProtection = true;
    public int accentChoice = 0;
    public int theme = 0;
    public boolean effects = true;
    public float effectAmount = 1.0f;
    public float effectSpeed = 1.0f;
    public float opacity = 1.0f;
    public boolean xmasLights = true;
    public boolean xmasDeco = true;
    public boolean handModule = true;
    public boolean droppedModule = true;
    public boolean totemModule = true;
    public boolean protectTools = true;
    public boolean lockHotbar = false;
    public boolean warnSound = true;
    public java.util.List<String> protectedItems = new java.util.ArrayList<>();
    public float handSide = 0.0f;
    public boolean lockInventory = false;
    public boolean protectArmor = true;
    public boolean lockOffhand = false;
    public boolean sneakDrops = false;
    public float lockSize = 1.0f;
    public float lockAlpha = 1.0f;
    public java.util.Map<String, Float> handSizes = new java.util.LinkedHashMap<>();
    public java.util.Map<String, Float> droppedSizes = new java.util.LinkedHashMap<>();
    public float handTilt = 0.0f;
    public float handScale = 1.0f;
    public float handHeight = 0.0f;
    public float droppedScale = 1.0f;
    public float totemScale = 1.0f;
    public boolean itemPhysics = true;
    public java.util.List<String> sellItems = new java.util.ArrayList<>();
    public String sellCommand = "sell";
    public int sellDelay = 2;
    public int sellMinStacks = 1;

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[TKOW] Config konnte nicht geladen werden: " + e);
        }
        return new Config();
    }

    public void resetModule(int module) {
        Config d = new Config();
        switch (module) {
            case 0 -> {
                dropProtection = d.dropProtection;
                protectTools = d.protectTools;
                protectArmor = d.protectArmor;
                lockHotbar = d.lockHotbar;
                lockInventory = d.lockInventory;
                lockOffhand = d.lockOffhand;
                warnSound = d.warnSound;
                sneakDrops = d.sneakDrops;
                lockSize = d.lockSize;
                lockAlpha = d.lockAlpha;
                protectedItems.clear();
            }
            case 1 -> {
                handModule = d.handModule;
                handScale = d.handScale;
                handHeight = d.handHeight;
                handSide = d.handSide;
                handTilt = d.handTilt;
                handSizes.clear();
            }
            case 2 -> {
                droppedModule = d.droppedModule;
                droppedScale = d.droppedScale;
                droppedSizes.clear();
                itemPhysics = d.itemPhysics;
            }
            default -> {
                totemModule = d.totemModule;
                totemScale = d.totemScale;
            }
        }
    }

    public void resetDesign() {
        Config d = new Config();
        accentChoice = d.accentChoice;
        theme = d.theme;
        effects = d.effects;
        effectAmount = d.effectAmount;
        effectSpeed = d.effectSpeed;
        opacity = d.opacity;
        xmasLights = d.xmasLights;
        xmasDeco = d.xmasDeco;
    }

    public void resetAll() {
        for (int module = 0; module < 4; module++) resetModule(module);
        resetDesign();
        sellItems.clear();
        sellDelay = 2;
        sellMinStacks = 1;
        sellCommand = "sell";
        enabled = true;
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[TKOW] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
