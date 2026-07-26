package io.github.chychyndr.speccam.mixin;

import io.github.chychyndr.speccam.SpecCamManager;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void speccam$hideHand(CallbackInfo ci) {
        if (SpecCamManager.isActive()) {
            ci.cancel();
        }
    }
}

