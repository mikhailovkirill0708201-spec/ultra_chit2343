package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void nova$look(double dx, double dy, CallbackInfo ci) {
        var cam = NovaClient.FREECAM;
        if (cam.isEnabled() && (Object) this == MinecraftClient.getInstance().player) {
            cam.yaw += (float) dx * 0.15f;
            cam.pitch = MathHelper.clamp(cam.pitch + (float) dy * 0.15f, -90f, 90f);
            ci.cancel();
        }
    }
}
