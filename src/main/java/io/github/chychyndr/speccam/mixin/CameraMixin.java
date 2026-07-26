package io.github.chychyndr.speccam.mixin;

import io.github.chychyndr.speccam.SpecCamManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private float eyeHeightOld;

    @Shadow
    private float eyeHeight;

    @Inject(method = "setEntity", at = @At("HEAD"))
    private void speccam$setEntity(Entity entity, CallbackInfo ci) {
        if (SpecCamManager.isSwitchingCamera() && entity != null) {
            this.eyeHeightOld = this.eyeHeight = entity.getEyeHeight();
        }
    }
}

