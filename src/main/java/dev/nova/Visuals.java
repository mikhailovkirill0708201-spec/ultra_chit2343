package dev.nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.*;

public final class Visuals {
    private static void line(Vec3d a, Vec3d b, int color) { GizmoDrawing.line(a, b, color, 2f); }

    private static Vec3d ring(Vec3d c, double r, int i) {
        double a = Math.PI * 2 * i / 32;
        return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    // Визуалы только косметические и только вокруг себя, поэтому cheat = false
    public abstract static class Visual extends Module {
        Visual(String name) { super(name, Category.VISUALS, false); }
        void draw() {}
        void hud(DrawContext ctx) {}
    }

    public static class ChinaHat extends Visual {
        ChinaHat() { super("China Hat"); }
        @Override void draw() {
            if (mc.options.getPerspective().isFirstPerson() && !NovaClient.FREECAM.isEnabled()) return;
            Vec3d p = mc.player.getLerpedPos(0.5f);
            Vec3d base = p.add(0, mc.player.getHeight() - 0.08, 0), top = base.add(0, 0.38, 0);
            for (int i = 0; i < 32; i++) {
                int color = Hud.rainbow(i / 32f);
                line(ring(base, 0.6, i), ring(base, 0.6, i + 1), color);
                line(ring(base, 0.6, i), top, color);
            }
        }
    }

    public static class JumpCircles extends Visual {
        private final Map<Vec3d, Integer> circles = new HashMap<>();
        private boolean ground;
        JumpCircles() { super("JumpCircles"); }
        @Override public void onTick() {
            if (ground && !mc.player.isOnGround() && mc.player.getVelocity().y > 0) circles.put(mc.player.getEntityPos().add(0, 0.05, 0), 0);
            ground = mc.player.isOnGround();
            circles.replaceAll((p, age) -> age + 1);
            circles.values().removeIf(age -> age > 15);
        }
        @Override void draw() {
            circles.forEach((c, age) -> {
                int color = (Hud.rainbow(age / 30f) & 0xFFFFFF) | (255 - age * 15) << 24;
                for (int i = 0; i < 32; i++) line(ring(c, age * 0.12, i), ring(c, age * 0.12, i + 1), color);
            });
        }
        @Override public void onDisable() { circles.clear(); }
    }

    public static class Trail extends Visual {
        private final ArrayDeque<Vec3d> points = new ArrayDeque<>();
        Trail() { super("Trail"); }
        @Override public void onTick() {
            points.add(mc.player.getEntityPos().add(0, 0.4, 0));
            if (points.size() > 30) points.removeFirst();
        }
        @Override void draw() {
            Vec3d last = null;
            int i = 0;
            for (Vec3d p : points) {
                if (last != null && last.squaredDistanceTo(p) < 16) line(last, p, Hud.rainbow(i++ / 30f));
                last = p;
            }
        }
        @Override public void onDisable() { points.clear(); }
    }

    public static class Crosshair extends Visual {
        Crosshair() { super("Crosshair"); }
        @Override void hud(DrawContext ctx) {
            int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2, c = Hud.rainbow(0);
            ctx.fill(x - 7, y, x - 2, y + 1, c);
            ctx.fill(x + 3, y, x + 8, y + 1, c);
            ctx.fill(x, y - 7, x + 1, y - 2, c);
            ctx.fill(x, y + 3, x + 1, y + 8, c);
        }
    }

    public static class Buffs extends Visual {
        Buffs() { super("Buffs HUD"); }
        @Override void hud(DrawContext ctx) {
            int y = ctx.getScaledWindowHeight() / 2;
            for (var e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                String text = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time;
                ctx.fill(4, y - 2, mc.textRenderer.getWidth(text) + 14, y + 10, 0xB011131F);
                ctx.fill(4, y - 2, 6, y + 10, 0xFF000000 | e.getEffectType().value().getColor());
                ctx.drawTextWithShadow(mc.textRenderer, text, 10, y, 0xFFFFFFFF);
                y += 14;
            }
        }
    }

    public static class Info extends Visual {
        Info() { super("Info HUD"); }
        @Override void hud(DrawContext ctx) {
            var p = mc.player.getBlockPos();
            String text = "FPS " + mc.getCurrentFps() + "  XYZ " + p.getX() + " " + p.getY() + " " + p.getZ();
            ctx.drawTextWithShadow(mc.textRenderer, text, 6, ctx.getScaledWindowHeight() - 12, Hud.rainbow(0.3f));
        }
    }

    // Включает шейдерпак Iris. Вызов через reflection: без Iris мод тоже запустится
    public static class Shaders extends Visual {
        Shaders() { super("Shaders"); }
        private boolean set(boolean value) {
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object config = api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
                Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig")
                    .getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, value);
                return true;
            } catch (ReflectiveOperationException e) {
                return false;
            }
        }
        @Override public void onEnable() {
            if (!set(true)) mc.player.sendMessage(Text.literal("Nova: установите Iris и Sodium"), false);
        }
        @Override public void onDisable() { set(false); }
    }

    public static class Fireflies extends Visual {
        Fireflies() { super("Fireflies"); }
        @Override public void onTick() {
            var r = mc.player.getRandom();
            if (r.nextInt(3) != 0) return;
            mc.particleManager.addParticle(ParticleTypes.END_ROD,
                mc.player.getX() + r.nextDouble() * 16 - 8, mc.player.getY() + r.nextDouble() * 4,
                mc.player.getZ() + r.nextDouble() * 16 - 8, 0, 0.01, 0);
        }
    }

    public static class HitParticles extends Visual {
        private int last;
        HitParticles() { super("HitParticles"); }
        @Override public void onTick() {
            if (last > 0) { last--; return; }
            if (!(mc.targetedEntity instanceof LivingEntity l) || l.hurtTime < 9) return;
            var r = mc.player.getRandom();
            for (int i = 0; i < 20; i++) {
                mc.particleManager.addParticle(ParticleTypes.END_ROD, l.getX(), l.getY() + l.getHeight() / 2, l.getZ(),
                    r.nextGaussian() * 0.12, r.nextGaussian() * 0.12, r.nextGaussian() * 0.12);
            }
            last = 8;
        }
    }
}
