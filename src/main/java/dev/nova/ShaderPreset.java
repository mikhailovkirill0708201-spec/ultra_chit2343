package dev.nova;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import java.io.*;
import java.nio.file.*;

public class ShaderPreset extends Visuals.Visual {
    private static final String[] FILES = {"settings.glsl", "sky.glsl", "shaders.properties", "block.properties",
        "lang/en_us.lang", "lang/ru_ru.lang", "gbuffers_skybasic.vsh", "gbuffers_skybasic.fsh",
        "gbuffers_terrain.vsh", "gbuffers_terrain.fsh", "gbuffers_water.vsh", "gbuffers_water.fsh",
        "shadow.vsh", "shadow.fsh", "composite.vsh", "composite.fsh", "final.vsh", "final.fsh"};
    private final int quality;

    ShaderPreset(String name, int quality) {
        super(name);
        this.quality = quality;
    }

    private static Path packs() { return FabricLoader.getInstance().getGameDir().resolve("shaderpacks"); }

    static void install() {
        try {
            for (String file : FILES) {
                Path target = packs().resolve("Nova/shaders/" + file);
                Files.createDirectories(target.getParent());
                try (InputStream in = ShaderPreset.class.getResourceAsStream("/nova_pack/shaders/" + file)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            System.err.println("Nova shaders: " + e.getMessage());
        }
    }

    private static boolean shaders(boolean on) {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object config = api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
            Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig")
                .getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, on);
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @Override public void onEnable() {
        for (Module m : ModuleManager.MODULES) {
            if (m != this && m instanceof ShaderPreset) m.setEnabled(false);
        }
        try {
            Files.writeString(packs().resolve("Nova.txt"), "QUALITY=" + quality + "\n");
        } catch (IOException e) {
            System.err.println("Nova shaders: " + e.getMessage());
        }
        shaders(false);
        if (!shaders(true)) mc.player.sendMessage(Text.literal("Nova: установите Iris и Sodium"), false);
    }

    @Override public void onDisable() { shaders(false); }
}
