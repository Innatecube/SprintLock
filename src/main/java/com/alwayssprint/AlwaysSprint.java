package com.alwayssprint;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Core configuration manager for the Always Sprint mod.
 * Loads and saves the mod's enabled/disabled state from/to a properties file.
 */
public final class AlwaysSprint {

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("alwayssprint.properties");

    private static boolean enabled = true;

    private AlwaysSprint() {}

    public static void init() {
        load();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
        if (value) {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.options != null && mc.options.keySprint != null) {
                    if (!mc.options.keySprint.isDown()) {
                        mc.options.keySprint.setDown(true);
                    }
                }
            } catch (NoClassDefFoundError | Exception e) {
                // Ignore if called during early startup where classes/options are not fully initialized
            }
        }
    }

    private static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            props.load(in);
            enabled = Boolean.parseBoolean(props.getProperty("enabled", "true"));
        } catch (IOException e) {
            enabled = true;
        }
    }

    private static void save() {
        Properties props = new Properties();
        props.setProperty("enabled", Boolean.toString(enabled));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
                props.store(out, "Sprint Lock Configuration");
            }
        } catch (IOException e) {
            // Silently fail - config will use defaults next load
        }
    }
}
