package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean thirdPerson;
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void nova$freecam(CallbackInfo ci) {
        var cam = NovaClient.FREECAM;
        if (!cam.isEnabled()) return;
        var p = cam.prev.lerp(cam.pos, net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false));
        setRotation(cam.yaw, cam.pitch);
        setPos(p.x, p.y, p.z);
        thirdPerson = true;
    }
}
