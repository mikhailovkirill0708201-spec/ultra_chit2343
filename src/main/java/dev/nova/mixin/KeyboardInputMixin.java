package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void nova$freeze(CallbackInfo ci) {
        if (NovaClient.FREECAM.isEnabled()) {
            playerInput = PlayerInput.DEFAULT;
            movementVector = net.minecraft.util.math.Vec2f.ZERO;
        }
    }
}
