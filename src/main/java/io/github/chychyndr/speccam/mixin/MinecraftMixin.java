package io.github.chychyndr.speccam.mixin;

import io.github.chychyndr.speccam.SpecCamManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void speccam$blockAttack(CallbackInfoReturnable<Boolean> cir) {
        if (SpecCamManager.isActive()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void speccam$blockContinuedAttack(boolean down, CallbackInfo ci) {
        if (SpecCamManager.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
    private void speccam$blockPick(CallbackInfo ci) {
        if (SpecCamManager.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void speccam$blockUse(CallbackInfo ci) {
        if (SpecCamManager.isActive()) {
            ci.cancel();
        }
    }
}

