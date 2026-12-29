package dev.nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Modules {
    public static class KillAura extends Module {
        KillAura() { super("KillAura", Category.COMBAT, true); }

        @Override public void onTick() {
            if (mc.currentScreen != null || mc.player.isUsingItem() || mc.player.isSpectator()) return;
            LivingEntity target = null;
            double best = 16;
            for (Entity e : mc.world.getEntities()) {
                boolean valid = e instanceof HostileEntity
                    || (e instanceof PlayerEntity p && p != mc.player && !p.isCreative() && !p.isSpectator());
                double d = mc.player.squaredDistanceTo(e);
                if (valid && e instanceof LivingEntity l && l.isAlive() && d <= best && mc.player.canSee(e)) {
                    target = l;
                    best = d;
                }
            }
            if (target == null) return;
            Vec3d v = target.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
            float yaw = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90f;
            float pitch = (float) -Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z)));
            float diff = MathHelper.wrapDegrees(yaw - mc.player.getYaw());
            mc.player.setYaw(mc.player.getYaw() + MathHelper.clamp(diff, -20f, 20f));
            mc.player.setPitch(mc.player.getPitch() + MathHelper.clamp(pitch - mc.player.getPitch(), -15f, 15f));
            if (Math.abs(diff) < 25f && mc.player.getAttackCooldownProgress(0.5f) >= 1f) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    public static class AutoTotem extends Module {
        AutoTotem() { super("AutoTotem", Category.COMBAT, true); }

        @Override public void onTick() {
            var off = mc.player.getOffHandStack();
            if (off.isOf(Items.TOTEM_OF_UNDYING) || !(off.isEmpty() || mc.player.getHealth() < 8f)) return;
            if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
            for (int i = 0; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                        i < 9 ? i + 36 : i, 40, SlotActionType.SWAP, mc.player);
                    return;
                }
            }
        }
    }

    public static class AutoDodge extends Module {
        private int cooldown;
        AutoDodge() { super("AutoDodge", Category.COMBAT, true); }

        @Override public void onTick() {
            if (cooldown > 0) { cooldown--; return; }
            if (!mc.player.isOnGround()) return;
            for (Entity e : mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(3))) {
                Vec3d to = mc.player.getEntityPos().subtract(e.getEntityPos());
                boolean projectile = e instanceof ProjectileEntity
                    && e.getVelocity().lengthSquared() > 0.05 && e.getVelocity().dotProduct(to) > 0;
                if (!projectile && !(e instanceof HostileEntity)) continue;
                Vec3d side = new Vec3d(-to.z, 0, to.x).normalize().multiply(mc.player.getRandom().nextBoolean() ? 0.7 : -0.7);
                mc.player.setVelocity(side.x, 0.2, side.z);
                cooldown = 15;
                return;
            }
        }
    }

    public static class Speed extends Module {
        Speed() { super("Speed", Category.MOVEMENT, true); }

        @Override public void onTick() {
            if (!mc.player.isOnGround() || NovaClient.FREECAM.isEnabled() || mc.currentScreen != null) return;
            int f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
            int s = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
            if (f == 0 && s == 0) return;
            Vec3d dir = new Vec3d(s, 0, f).normalize().multiply(0.42).rotateY((float) Math.toRadians(-mc.player.getYaw()));
            mc.player.setVelocity(dir.x, mc.player.getVelocity().y, dir.z);
        }
    }

    public static class Flight extends Module {
        Flight() { super("Flight", Category.MOVEMENT, true); }

        @Override public void onTick() {
            mc.player.getAbilities().allowFlying = true;
            mc.player.getAbilities().flying = true;
            mc.player.getAbilities().setFlySpeed(0.1f);
        }

        @Override public void onDisable() {
            if (mc.player == null) return;
            var a = mc.player.getAbilities();
            a.setFlySpeed(0.05f);
            if (!mc.player.isCreative() && !mc.player.isSpectator()) {
                a.allowFlying = false;
                a.flying = false;
            }
        }
    }

    public static class Spider extends Module {
        Spider() { super("Spider", Category.MOVEMENT, true); }

        @Override public void onTick() {
            if (mc.player.horizontalCollision) {
                Vec3d v = mc.player.getVelocity();
                mc.player.setVelocity(v.x, 0.2, v.z);
            }
        }
    }

    public static class AutoEat extends Module {
        private int previous = -1;
        AutoEat() { super("AutoEat", Category.PLAYER, true); }

        @Override public void onTick() {
            var inv = mc.player.getInventory();
            if (mc.currentScreen != null) { stop(); return; }
            if (previous == -1) {
                if (mc.player.getHungerManager().getFoodLevel() >= 14) return;
                for (int i = 0; i < 9; i++) {
                    var stack = inv.getStack(i);
                    if (stack.contains(DataComponentTypes.FOOD) && !stack.isOf(Items.ROTTEN_FLESH)
                            && !stack.isOf(Items.SPIDER_EYE) && !stack.isOf(Items.PUFFERFISH)
                            && !stack.isOf(Items.CHORUS_FRUIT) && !stack.isOf(Items.POISONOUS_POTATO)) {
                        previous = inv.getSelectedSlot();
                        inv.setSelectedSlot(i);
                        break;
                    }
                }
                stop();
            } else if (mc.player.getHungerManager().getFoodLevel() >= 18) {
                    if (!mc.player.getMainHandStack().contains(DataComponentTypes.FOOD)) {
                return;
            }
            if (previous != -1) mc.options.useKey.setPressed(true);
        }
              }
        private void stop() {
        
      
        
            if (previous == -1) return;
        
            mc.options.useKey.setPressed(false);
            if (mc.player != null) mc.player.getInventory().setSelectedSlot(previous);
            previous = -1;
        }

        @Override public void onDisable() { stop(); }
    }

    public static class ArmorAlert extends Module {
        private boolean low;
        private int timer;
        ArmorAlert() { super("ArmorAlert", Category.PLAYER, false); }

        @Override public void onTick() {
            low = false;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var s = mc.player.getEquippedStack(slot);
                if (s.isDamageable() && (s.getMaxDamage() - s.getDamage()) < s.getMaxDamage() * 0.2) low = true;
            }
            if (!low) timer = 0;
            else if (timer++ % 40 == 0) mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1f, 1.6f);
        }

        void render(DrawContext ctx) {
            if (isEnabled() && low && mc.player != null) {
                ctx.drawCenteredTextWithShadow(mc.textRenderer, "⚠ БРОНЯ ПОЧТИ СЛОМАНА ⚠",
                    ctx.getScaledWindowWidth() / 2, 30, 0xFFFF3333);
            }
        }
    }

    public static class HighJump extends Module {
        HighJump() { super("HighJump", Category.MOVEMENT, true); }
        @Override public void onTick() {
            if (mc.currentScreen == null && !NovaClient.FREECAM.isEnabled() && mc.player.isOnGround() && mc.options.jumpKey.isPressed()) {
                Vec3d v = mc.player.getVelocity();
                mc.player.setVelocity(v.x, 0.8, v.z);
            }
        }
    }

    public static class AutoSprint extends Module {
        AutoSprint() { super("AutoSprint", Category.MOVEMENT, true); }
        @Override public void onTick() {
            if (mc.options.forwardKey.isPressed() && !mc.player.horizontalCollision && !mc.player.isSneaking()) mc.player.setSprinting(true);
        }
    }

    public static class NoFall extends Module {
        NoFall() { super("NoFall", Category.MOVEMENT, true); }
        @Override public void onTick() {
            if (mc.player.fallDistance > 2 || mc.player.getVelocity().y < -0.6) {
                mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
            }
        }
    }

    public static class Fullbright extends Module {
        Fullbright() { super("Fullbright", Category.RENDER, true); }
        @Override public void onTick() {
            mc.player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
        @Override public void onDisable() {
            if (mc.player != null) mc.player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION);
        }
    }

    public static class MobEsp extends Module {
        MobEsp() { super("MobESP", Category.RENDER, true); }
    }

    public static class AimBot extends Module {
        AimBot() { super("AimBot", Category.COMBAT, true); }
        @Override public void onTick() {
            if (mc.currentScreen != null || NovaClient.FREECAM.isEnabled()) return;
            LivingEntity target = null;
            double best = 45; // угол обзора захвата, градусы
            Vec3d look = mc.player.getRotationVec(1f);
            for (Entity e : mc.world.getEntities()) {
                if (e == mc.player || !(e instanceof HostileEntity || e instanceof PlayerEntity) || !(e instanceof LivingEntity l)
                        || !l.isAlive() || e.isSpectator() || mc.player.distanceTo(e) > 40 || !mc.player.canSee(e)) continue;
                Vec3d dir = e.getBoundingBox().getCenter().subtract(mc.player.getEyePos()).normalize();
                double angle = Math.toDegrees(Math.acos(MathHelper.clamp(look.dotProduct(dir), -1.0, 1.0)));
                if (angle < best) { best = angle; target = l; }
            }
            if (target == null) return;
            Vec3d v = target.getEyePos().subtract(mc.player.getEyePos());
            float yaw = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90f;
            float pitch = (float) -Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z)));
            if (mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW)) pitch -= (float) v.length() * 0.16f;
            mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()) * 0.4f);
            mc.player.setPitch(mc.player.getPitch() + (pitch - mc.player.getPitch()) * 0.4f);
        }
    }

    public static class TriggerBot extends Module {
        TriggerBot() { super("TriggerBot", Category.COMBAT, true); }
        @Override public void onTick() {
            if (mc.currentScreen == null && !mc.player.isUsingItem() && mc.targetedEntity instanceof LivingEntity l && l.isAlive()
                    && mc.player.getAttackCooldownProgress(0.5f) >= 1f) {
                mc.interactionManager.attackEntity(mc.player, l);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    public static class AirJump extends Module {
        private boolean wasDown;
        AirJump() { super("AirJump", Category.MOVEMENT, true); }
        @Override public void onTick() {
            boolean down = mc.currentScreen == null && mc.options.jumpKey.isPressed();
            if (down && !wasDown && !mc.player.isOnGround() && !NovaClient.FREECAM.isEnabled()) {
                Vec3d v = mc.player.getVelocity();
                mc.player.setVelocity(v.x, 0.5, v.z);
            }
            wasDown = down;
        }
    }

    public static class Jesus extends Module {
        Jesus() { super("Jesus", Category.MOVEMENT, true); }
        @Override public void onTick() {
            if (mc.player.isTouchingWater() && !mc.player.isSneaking()) {
                Vec3d v = mc.player.getVelocity();
                mc.player.setVelocity(v.x, 0.11, v.z);
            }
        }
    }

    public static class Step extends Module {
        Step() { super("Step", Category.MOVEMENT, true); }
        private void height(double value) {
            if (mc.player == null) return;
            var a = mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT);
            if (a != null) a.setBaseValue(value);
        }
        @Override public void onTick() { height(1.1); }
        @Override public void onDisable() { height(0.6); }
    }

    public static class Glide extends Module {
        Glide() { super("Glide", Category.MOVEMENT, true); }
        @Override public void onTick() {
            Vec3d v = mc.player.getVelocity();
            if (!mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isSneaking() && v.y < -0.08) {
                mc.player.setVelocity(v.x, -0.08, v.z);
            }
        }
    }

    public static class AutoWalk extends Module {
        AutoWalk() { super("AutoWalk", Category.PLAYER, true); }
        @Override public void onTick() { if (mc.currentScreen == null) mc.options.forwardKey.setPressed(true); }
        @Override public void onDisable() { mc.options.forwardKey.setPressed(false); }
    }

    public static class AutoTool extends Module {
        AutoTool() { super("AutoTool", Category.PLAYER, true); }
        @Override public void onTick() {
            if (mc.currentScreen != null || !mc.options.attackKey.isPressed()
                    || !(mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit)) return;
            var state = mc.world.getBlockState(hit.getBlockPos());
            if (state.isAir()) return;
            var inv = mc.player.getInventory();
            int best = inv.getSelectedSlot();
            for (int i = 0; i < 9; i++) {
                if (inv.getStack(i).getMiningSpeedMultiplier(state) > inv.getStack(best).getMiningSpeedMultiplier(state)) best = i;
            }
            inv.setSelectedSlot(best);
        }
    }

    public static class Zoom extends Module {
        private int fov;
        Zoom() { super("Zoom", Category.PLAYER, false); }
        @Override public void onEnable() {
            fov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        }
        @Override public void onDisable() { mc.options.getFov().setValue(fov); }
    }

    public static class Tracers extends Module {
        Tracers() { super("Tracers", Category.RENDER, true); }
    }
}
