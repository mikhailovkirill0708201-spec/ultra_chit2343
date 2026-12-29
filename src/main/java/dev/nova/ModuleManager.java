package dev.nova;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();
    private static final Set<String> SERVERS = new HashSet<>();
    private static boolean menuDown;

    /** config/nova_servers.txt: по одному адресу сервера, где читы разрешены. */
    static void loadServers() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("nova_servers.txt");
        try {
            if (Files.notExists(file)) Files.writeString(file, "# адреса серверов, где разрешены читы\n");
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank() && !line.startsWith("#")) SERVERS.add(line.trim().toLowerCase(Locale.ROOT));
            }
        } catch (IOException e) {
            System.err.println("Nova: " + e.getMessage());
        }
    }

    public static boolean cheatsAllowed() {
         return true;
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            MODULES.stream().filter(m -> m.cheat).forEach(m -> m.setEnabled(false));
            return;
        }
        var window = mc.getWindow();
        boolean k = InputUtil.isKeyPressed(window, 75); // GLFW_KEY_K
        if (k && !menuDown && mc.currentScreen == null) mc.setScreen(new ClickGui());
        menuDown = k;
        for (Module m : MODULES) {
            boolean down = m.key != -1 && InputUtil.isKeyPressed(window, m.key);
            if (down && !m.wasDown && mc.currentScreen == null) m.setEnabled(!m.isEnabled());
            m.wasDown = down;
            if (m.cheat && !cheatsAllowed()) m.setEnabled(false);
            if (m.isEnabled()) m.onTick();
        }
    }
}
