package dev.nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.util.*;

public class ClickGui extends Screen {
    private static Module.Category tab = Module.Category.COMBAT;
    private final Map<Object, Float> hover = new HashMap<>();
    private final long opened = System.currentTimeMillis();
    private Module binding;

    ClickGui() { super(Text.literal("Nova")); }

    private int left() { return width / 2 - 180; }
    private int top() { return height / 2 - 112; }

    private List<Module> shown() {
        return ModuleManager.MODULES.stream().filter(m -> m.category == tab).toList();
    }

    private static boolean over(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 20;
    }

    private static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x, y + 2, x + 2, y + h - 2, color);
        ctx.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    // Кнопка плавно увеличивается при наведении
    private void button(DrawContext ctx, Object id, int x, int y, int w, String label, boolean on, int accent, int mx, int my, float delta) {
        float h = MathHelper.lerp(Math.min(1f, delta * 0.5f), hover.getOrDefault(id, 0f), over(mx, my, x, y, w) ? 1f : 0f);
        hover.put(id, h);
        int g = Math.round(h * 2);
        if (on) round(ctx, x - g - 1, y - g - 1, w + g * 2 + 2, 22 + g * 2, accent);
        round(ctx, x - g, y - g, w + g * 2, 20 + g * 2, on ? 0xFF2A2F4A : h > 0.5f ? 0xFF262B42 : 0xFF1B1F31);
        ctx.fill(x + 5, y + 7, x + 11, y + 13, on ? accent : 0xFF4A5070);
        ctx.drawTextWithShadow(textRenderer, label, x + 16, y + 6, on ? 0xFFFFFFFF : 0xFFAAB0C8);
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        float open = Math.min(1f, (System.currentTimeMillis() - opened) / 180f);
        int x = left(), y = top() + Math.round((1 - open) * (1 - open) * 30);
        ctx.fillGradient(0, 0, width, height, 0x30101030, 0x90301860);
        round(ctx, x - 2, y - 2, 364, 228, Hud.rainbow(0));
        round(ctx, x, y, 360, 224, 0xF5101320);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ NOVA CLIENT ✦", x + 180, y + 10, Hud.rainbow(0.1f));
        for (Module.Category c : Module.Category.values()) {
            button(ctx, c, x + 8 + c.ordinal() * 69, y + 28, 66, c.name(), c == tab, Hud.rainbow(c.ordinal() * 0.08f), mx, my, delta);
        }
        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            String label = m.name;
            if (binding == m) label = "Клавиша...";
            else if (m.key != -1) label += " [" + InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString() + "]";
            button(ctx, m, x + 8 + (i / 6) * 174, y + 56 + (i % 6) * 24, 150, label, m.isEnabled(), Hud.rainbow(i * 0.06f), mx, my, delta);
        }
        if (tab == Module.Category.RENDER) {
            for (BlockEsp.Ore o : BlockEsp.Ore.values()) {
                button(ctx, o, x + 168 + (o.ordinal() / 5) * 94, y + 56 + (o.ordinal() % 5) * 24, 90, o.title, o.on, o.color, mx, my, delta);
            }
        }
        String hint = ModuleManager.cheatsAllowed() ? "ЛКМ: вкл/выкл   ПКМ: бинд   Esc: сброс"
            : "Этого сервера нет в nova_servers.txt";
        ctx.drawCenteredTextWithShadow(textRenderer, hint, x + 180, y + 208, 0xFF8088A8);
    }

    @Override public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int button = click.button();
        int x = left(), y = top();
        for (Module.Category c : Module.Category.values()) {
            if (over(mx, my, x + 8 + c.ordinal() * 69, y + 28, 66)) { tab = c; binding = null; return true; }
        }
        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            if (over(mx, my, x + 8 + (i / 6) * 174, y + 56 + (i % 6) * 24, 150)) {
                Module m = list.get(i);
                if (button == 1) binding = m; else if (button == 0) m.setEnabled(!m.isEnabled());
                return true;
            }
        }
        if (tab == Module.Category.RENDER) {
            for (BlockEsp.Ore o : BlockEsp.Ore.values()) {
                if (over(mx, my, x + 168 + (o.ordinal() / 5) * 94, y + 56 + (o.ordinal() % 5) * 24, 90)) {
                    o.on = !o.on;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        int key = input.key();
        if (binding != null) {
            binding.key = key == 256 || key == 75 ? -1 : key;
            binding.wasDown = true;
            binding = null;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public void removed() { Config.save(); }

    @Override public boolean shouldPause() { return false; }
}
