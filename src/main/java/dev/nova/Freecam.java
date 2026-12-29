package dev.nova;

import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {
    public Vec3d pos = Vec3d.ZERO, prev = Vec3d.ZERO;
    public float yaw, pitch;

    Freecam() { super("Freecam", Category.RENDER, true); }

    @Override public void onEnable() {
        pos = prev = mc.player.getEyePos();
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
        mc.chunkCullingEnabled = false;
    }

    @Override public void onDisable() { mc.chunkCullingEnabled = true; }

    @Override public void onTick() {
        prev = pos;
        if (mc.currentScreen != null) return;
        int f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        int s = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
        int u = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
        double speed = mc.options.sprintKey.isPressed() ? 1.4 : 0.6;
        Vec3d move = new Vec3d(s, 0, f).normalize().rotateY((float) Math.toRadians(-yaw)).add(0, u, 0);
        pos = pos.add(move.multiply(speed));
    }
}
