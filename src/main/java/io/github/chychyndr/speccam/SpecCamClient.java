package io.github.chychyndr.speccam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import io.github.chychyndr.speccam.command.SpecCamCommands;

public final class SpecCamClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SpecCamCommands.register();
        ClientTickEvents.START_CLIENT_TICK.register(SpecCamManager::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> SpecCamManager.resetSilently());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SpecCamManager.resetSilently());
    }
}
