package dev.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import java.util.Collections;

public class NovaClient implements ClientModInitializer {
    public static final Freecam FREECAM = new Freecam();
    public static final BlockEsp ESP = new BlockEsp();
    public static final Modules.MobEsp MOBS = new Modules.MobEsp();
    public static final Modules.Tracers TRACERS = new Modules.Tracers();

    @Override
    public void onInitializeClient() {
        ModuleManager.loadServers();
        ShaderPreset.install();
        Modules.ArmorAlert armor = new Modules.ArmorAlert();
        Collections.addAll(ModuleManager.MODULES,
            new Modules.KillAura(), new Modules.AimBot(), new Modules.TriggerBot(), new Modules.AutoTotem(), new Modules.AutoDodge(),
            new Modules.Speed(), new Modules.Flight(), new Modules.Spider(), new Modules.HighJump(), new Modules.AutoSprint(),
            new Modules.NoFall(), new Modules.AirJump(), new Modules.Jesus(), new Modules.Step(), new Modules.Glide(),
            ESP, MOBS, TRACERS, FREECAM, new Modules.Fullbright(),
            armor, new Modules.AutoEat(), new Modules.AutoWalk(), new Modules.AutoTool(), new Modules.Zoom(),
            new Visuals.Shaders(), new ShaderPreset("Potato", 0), new ShaderPreset("Medium", 1), new ShaderPreset("High", 2),
            new Visuals.Fireflies(), new Visuals.HitParticles(),
            new Visuals.ChinaHat(), new Visuals.JumpCircles(), new Visuals.Trail(),
            new Visuals.Crosshair(), new Visuals.Buffs(), new Visuals.Info());

        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Config.restore();
            ModuleManager.tick(mc);
            if (mc.player == null || mc.world == null) return;
            try (var scope = mc.newGizmoScope()) {
                ESP.draw();
                for (Module m : ModuleManager.MODULES) {
                    if (m instanceof Visuals.Visual v && v.isEnabled()) v.draw();
                }
            }
        });
        HudElementRegistry.addLast(Identifier.of("nova", "hud"), (ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            armor.render(ctx);
            Hud.render(ctx);
            for (Module m : ModuleManager.MODULES) {
                if (m instanceof Visuals.Visual v && v.isEnabled()) v.hud(ctx);
            }
        });
    }
}
