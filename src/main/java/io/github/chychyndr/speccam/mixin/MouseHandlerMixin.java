package io.github.chychyndr.speccam.mixin;

import io.github.chychyndr.speccam.SpecCamManager;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Redirect(
            method = "turnPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
            )
    )
    private void speccam$blockLocalPlayerTurn(LocalPlayer player, double yRot, double xRot) {
        if (!SpecCamManager.isActive()) {
            player.turn(yRot, xRot);
        }
    }
}

