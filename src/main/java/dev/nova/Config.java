package dev.nova;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** config/nova.properties: бинды, выбранные руды и включённые визуалы. */
public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");
    private static final Properties DATA = new Properties();
    private static boolean restored;

    static void load() {
        if (Files.exists(FILE)) {
            try (Reader in = Files.newBufferedReader(FILE)) {
                DATA.load(in);
            } catch (IOException e) {
                System.err.println("Nova config: " + e.getMessage());
            }
        }
        for (Module m : ModuleManager.MODULES) {
            try {
                m.key = Integer.parseInt(DATA.getProperty("bind." + m.name, "-1"));
            } catch (NumberFormatException e) {
                m.key = -1;
            }
        }
        for (BlockEsp.Ore ore : BlockEsp.Ore.values()) {
            ore.on = Boolean.parseBoolean(DATA.getProperty("ore." + ore.name(), "true"));
        }
    }

    // Визуалы включаются, когда игрок уже в мире
    static void restore() {
        if (restored || Module.mc.player == null) return;
        restored = true;
        for (Module m : ModuleManager.MODULES) {
            if (!m.cheat && Boolean.parseBoolean(DATA.getProperty("on." + m.name))) m.setEnabled(true);
        }
    }

    static void save() {
        for (Module m : ModuleManager.MODULES) {
            DATA.setProperty("bind." + m.name, String.valueOf(m.key));
            if (!m.cheat) DATA.setProperty("on." + m.name, String.valueOf(m.isEnabled()));
        }
        for (BlockEsp.Ore ore : BlockEsp.Ore.values()) DATA.setProperty("ore." + ore.name(), String.valueOf(ore.on));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            DATA.store(out, "Nova Client");
        } catch (IOException e) {
            System.err.println("Nova config: " + e.getMessage());
        }
    }
}
