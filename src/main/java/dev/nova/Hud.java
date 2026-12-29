package dev.nova;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class Hud {
    public static int rainbow(float shift) {
        float hue = ((System.currentTimeMillis() % 4000) / 4000f + shift) % 1f;
        return 0xFF000000 | MathHelper.hsvToRgb(hue, 0.55f, 1f);
    }

    static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        ctx.fill(4, 4, 86, 18, 0xB011131F);
        ctx.fill(4, 4, 6, 18, rainbow(0));
        ctx.drawTextWithShadow(mc.textRenderer, "NOVA CLIENT", 11, 7, rainbow(0));
        int y = 4, i = 0;
        for (Module m : ModuleManager.MODULES) {
            if (!m.isEnabled()) continue;
            int w = mc.textRenderer.getWidth(m.name);
            int right = ctx.getScaledWindowWidth() - 4;
            ctx.fill(right - w - 8, y, right, y + 12, 0x9011131F);
            ctx.fill(right - 2, y, right, y + 12, rainbow(i * 0.07f));
            ctx.drawTextWithShadow(mc.textRenderer, m.name, right - w - 5, y + 2, rainbow(i++ * 0.07f));
            y += 12;
        }
        if (!NovaClient.ESP.isEnabled()) return;
        y = 24;
        for (BlockEsp.Ore ore : BlockEsp.Ore.values()) {
            int n = NovaClient.ESP.count(ore);
            if (ore.on && n > 0) {
                ctx.drawTextWithShadow(mc.textRenderer, ore.title + ": " + n, 6, y, ore.color);
                y += 10;
            }
        }
    }
}
