package dev.synth.hitbox;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SynthConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("synth-hitbox.properties");
    private static final Properties VALUES = new Properties();

    public static boolean fullBright = true;
    public static boolean lowShield = true;
    public static boolean lowFire = true;
    public static boolean cleanWater = true;
    public static boolean cleanLava = true;
    public static boolean noPumpkinOverlay = true;
    public static boolean noBlockBreakParticles = true;

    public static boolean smallerGoldenApples = true;
    public static boolean smallerEnderPearls = true;
    public static boolean smallerWindCharges = true;
    public static boolean smallerTotemPops = true;
    public static float globalItemScale = 0.70f;

    public static boolean searchBlocks = false;
    public static String searchHighlightColor = "white";
    public static int searchRadius = 24;

    public static boolean playerHitboxes = false;
    public static float hitboxWidth = 0.60f;
    public static float hitboxHeight = 0.20f;
    public static String playerHitboxColor = "cyan";

    private SynthConfig() {}

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    VALUES.load(reader);
                }
            }
            fullBright = bool("fullBright", fullBright);
            lowShield = bool("lowShield", lowShield);
            lowFire = bool("lowFire", lowFire);
            cleanWater = bool("cleanWater", cleanWater);
            cleanLava = bool("cleanLava", cleanLava);
            noPumpkinOverlay = bool("noPumpkinOverlay", noPumpkinOverlay);
            noBlockBreakParticles = bool("noBlockBreakParticles", noBlockBreakParticles);
            smallerGoldenApples = bool("smallerGoldenApples", smallerGoldenApples);
            smallerEnderPearls = bool("smallerEnderPearls", smallerEnderPearls);
            smallerWindCharges = bool("smallerWindCharges", smallerWindCharges);
            smallerTotemPops = bool("smallerTotemPops", smallerTotemPops);
            globalItemScale = decimal("globalItemScale", globalItemScale);
            searchBlocks = bool("searchBlocks", searchBlocks);
            searchHighlightColor = VALUES.getProperty("searchHighlightColor", searchHighlightColor);
            searchRadius = integer("searchRadius", searchRadius);
            playerHitboxes = bool("playerHitboxes", playerHitboxes);
            hitboxWidth = decimal("hitboxWidth", hitboxWidth);
            hitboxHeight = decimal("hitboxHeight", hitboxHeight);
            playerHitboxColor = VALUES.getProperty("playerHitboxColor", playerHitboxColor);
            save();
        } catch (IOException exception) {
            System.err.println("[Synth Hitbox] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        VALUES.setProperty("fullBright", Boolean.toString(fullBright));
        VALUES.setProperty("lowShield", Boolean.toString(lowShield));
        VALUES.setProperty("lowFire", Boolean.toString(lowFire));
        VALUES.setProperty("cleanWater", Boolean.toString(cleanWater));
        VALUES.setProperty("cleanLava", Boolean.toString(cleanLava));
        VALUES.setProperty("noPumpkinOverlay", Boolean.toString(noPumpkinOverlay));
        VALUES.setProperty("noBlockBreakParticles", Boolean.toString(noBlockBreakParticles));
        VALUES.setProperty("smallerGoldenApples", Boolean.toString(smallerGoldenApples));
        VALUES.setProperty("smallerEnderPearls", Boolean.toString(smallerEnderPearls));
        VALUES.setProperty("smallerWindCharges", Boolean.toString(smallerWindCharges));
        VALUES.setProperty("smallerTotemPops", Boolean.toString(smallerTotemPops));
        VALUES.setProperty("globalItemScale", Float.toString(globalItemScale));
        VALUES.setProperty("searchBlocks", Boolean.toString(searchBlocks));
        VALUES.setProperty("searchHighlightColor", searchHighlightColor);
        VALUES.setProperty("searchRadius", Integer.toString(searchRadius));
        VALUES.setProperty("playerHitboxes", Boolean.toString(playerHitboxes));
        VALUES.setProperty("hitboxWidth", Float.toString(hitboxWidth));
        VALUES.setProperty("hitboxHeight", Float.toString(hitboxHeight));
        VALUES.setProperty("playerHitboxColor", playerHitboxColor);

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                VALUES.store(writer, "Synth Hitbox settings");
            }
        } catch (IOException exception) {
            System.err.println("[Synth Hitbox] Could not save config: " + exception.getMessage());
        }
    }

    private static boolean bool(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
    }

    private static float decimal(String key, float fallback) {
        try {
            return Float.parseFloat(VALUES.getProperty(key, Float.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int integer(String key, int fallback) {
        try {
            return Integer.parseInt(VALUES.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
