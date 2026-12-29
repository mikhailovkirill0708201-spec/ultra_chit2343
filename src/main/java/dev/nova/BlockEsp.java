package dev.nova;

import net.minecraft.block.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.*;

public class BlockEsp extends Module {
    public enum Ore {
        DIAMOND("Алмазы", 0xFF33EEFF, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE),
        NETHERITE("Незерит", 0xFFB45CFF, Blocks.ANCIENT_DEBRIS),
        EMERALD("Изумруды", 0xFF33FF66, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE),
        GOLD("Золото", 0xFFFFD233, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE),
        IRON("Железо", 0xFFE0B090, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE),
        COPPER("Медь", 0xFFFF7A33, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE),
        REDSTONE("Редстоун", 0xFFFF3333, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE),
        LAPIS("Лазурит", 0xFF4466FF, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE),
        COAL("Уголь", 0xFF888888, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE),
        QUARTZ("Кварц", 0xFFFFFFFF, Blocks.NETHER_QUARTZ_ORE);

        final String title;
        final int color;
        final List<Block> blocks;
        boolean on = true;

        Ore(String title, int color, Block... blocks) {
            this.title = title;
            this.color = color;
            this.blocks = List.of(blocks);
        }
    }

    private final Map<BlockPos, Ore> found = new HashMap<>();

    BlockEsp() { super("BlockESP", Category.RENDER, true); }

    private static final int RADIUS = 48;
    private final Map<BlockPos, Ore> scanning = new HashMap<>();
    private BlockPos center;
    private int dx;

    // Скан по частям (8 слоёв за тик), чтобы игра не подвисала
    @Override public void onTick() {
        if (center == null) {
            center = NovaClient.FREECAM.isEnabled() ? BlockPos.ofFloored(NovaClient.FREECAM.pos) : mc.player.getBlockPos();
            dx = -RADIUS;
        }
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int n = 0; n < 8 && dx <= RADIUS; n++, dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (dx * dx + dy * dy + dz * dz > RADIUS * RADIUS) continue;
                    p.set(center, dx, dy, dz);
                    Block block = mc.world.getBlockState(p).getBlock();
                    for (Ore ore : Ore.values()) {
                        if (ore.on && ore.blocks.contains(block)) scanning.put(p.toImmutable(), ore);
                    }
                }
            }
        }
        if (dx > RADIUS) {
            found.clear();
            found.putAll(scanning);
            scanning.clear();
            center = null;
        }
    }

    @Override public void onDisable() {
        found.clear();
        scanning.clear();
        center = null;
    }

    int count(Ore ore) { return (int) found.values().stream().filter(o -> o == ore).count(); }

    void draw() {
        if (isEnabled()) {
            found.entrySet().stream().limit(2000).forEach(e ->
                GizmoDrawing.box(new Box(e.getKey()), DrawStyle.stroked(e.getValue().color)).ignoreOcclusion());
        }
        boolean mobs = NovaClient.MOBS.isEnabled(), tracers = NovaClient.TRACERS.isEnabled();
        if (!mobs && !tracers) return;
        Vec3d start = mc.player.getEyePos().add(mc.player.getRotationVec(1f));
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity)) continue;
            int color = e instanceof HostileEntity ? 0xFFFF4466 : e instanceof PlayerEntity ? 0xFF44CCFF : 0xFF66FF99;
            if (mobs) GizmoDrawing.box(e.getBoundingBox(), DrawStyle.stroked(color)).ignoreOcclusion();
            if (tracers) GizmoDrawing.line(start, e.getBoundingBox().getCenter(), color).ignoreOcclusion();
        }
    }
}
