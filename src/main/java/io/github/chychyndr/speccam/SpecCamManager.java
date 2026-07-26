package io.github.chychyndr.speccam;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class SpecCamManager {
    private static final int MISSING_TARGET_GRACE_TICKS = 8;
    private static final ClientInput BLOCKED_INPUT = new ClientInput() {
        @Override
        public void tick() {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
        }

        @Override
        public void makeJump() {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
        }
    };

    private static boolean active;
    private static UUID targetUuid;
    private static String targetName;
    private static Entity previousCameraEntity;
    private static CameraType previousCameraType;
    private static ClientLevel observedLevel;
    private static LocalPlayer localPlayerAtStart;
    private static int missingTargetTicks;
    private static boolean switchingCamera;

    private SpecCamManager() {
    }

    public static boolean start(AbstractClientPlayer target) {
        if (active) {
            return switchTo(target);
        }

        Minecraft client = Minecraft.getInstance();
        if (!isValidTarget(client, target)) {
            return false;
        }

        previousCameraEntity = client.getCameraEntity();
        previousCameraType = client.options.getCameraType();
        observedLevel = client.level;
        localPlayerAtStart = client.player;
        active = true;
        setTarget(target);
        attachCamera(client, target);
        blockLocalInput(client);
        sendMessage(Component.translatable("speccam.command.started", targetName));
        return true;
    }

    public static void stop() {
        stop(StopReason.MANUAL);
    }

    public static void stop(StopReason reason) {
        if (!active) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        String stoppedTargetName = targetName;

        if (reason == StopReason.DISCONNECT || reason == StopReason.LOCAL_PLAYER_MISSING) {
            resetSilently();
            return;
        }

        if (client.player != null && client.level != null) {
            Entity restoreEntity = canRestoreEntity(client, previousCameraEntity)
                    ? previousCameraEntity
                    : client.player;
            setCameraEntity(client, restoreEntity);

            if (previousCameraType != null) {
                client.options.setCameraType(previousCameraType);
            }

            client.player.input = new KeyboardInput(client.options);
        }

        clearState();

        if (client.player == null) {
            return;
        }

        if (reason == StopReason.MANUAL) {
            sendMessage(Component.translatable("speccam.command.stopped"));
        } else if (reason == StopReason.TARGET_LOST && stoppedTargetName != null) {
            sendMessage(Component.translatable("speccam.command.target_lost", stoppedTargetName));
        }
    }

    public static boolean switchTo(AbstractClientPlayer target) {
        if (!active) {
            return start(target);
        }

        Minecraft client = Minecraft.getInstance();
        if (!isValidTarget(client, target)) {
            return false;
        }

        setTarget(target);
        attachCamera(client, target);
        blockLocalInput(client);
        sendMessage(Component.translatable("speccam.command.switched", targetName));
        return true;
    }

    public static boolean cycle(int direction) {
        List<AbstractClientPlayer> players = getAvailablePlayers();
        if (players.isEmpty()) {
            return false;
        }

        int targetIndex;
        if (!active || targetUuid == null) {
            targetIndex = direction >= 0 ? 0 : players.size() - 1;
        } else {
            int currentIndex = -1;
            for (int i = 0; i < players.size(); i++) {
                if (players.get(i).getUUID().equals(targetUuid)) {
                    currentIndex = i;
                    break;
                }
            }

            if (currentIndex < 0) {
                targetIndex = direction >= 0 ? 0 : players.size() - 1;
            } else {
                targetIndex = Math.floorMod(currentIndex + Integer.signum(direction), players.size());
            }
        }

        return active ? switchTo(players.get(targetIndex)) : start(players.get(targetIndex));
    }

    public static void tick(Minecraft client) {
        if (!active) {
            return;
        }

        if (client.player == null || client.level == null) {
            stop(StopReason.LOCAL_PLAYER_MISSING);
            return;
        }

        if (client.level != observedLevel || client.player != localPlayerAtStart) {
            stop(StopReason.WORLD_CHANGED);
            return;
        }

        if (client.options.getCameraType() != CameraType.FIRST_PERSON) {
            client.options.setCameraType(CameraType.FIRST_PERSON);
        }
        blockLocalInput(client);

        AbstractClientPlayer target = getTarget();
        if (target == null) {
            missingTargetTicks++;
            if (missingTargetTicks >= MISSING_TARGET_GRACE_TICKS) {
                stop(StopReason.TARGET_LOST);
            }
            return;
        }

        missingTargetTicks = 0;
        targetName = target.getGameProfile().name();
        if (client.getCameraEntity() != target) {
            attachCamera(client, target);
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static UUID getTargetUuid() {
        return targetUuid;
    }

    public static String getTargetName() {
        return targetName;
    }

    public static AbstractClientPlayer getTarget() {
        Minecraft client = Minecraft.getInstance();
        if (!active || targetUuid == null || client.level == null) {
            return null;
        }

        for (AbstractClientPlayer player : client.level.players()) {
            if (isAvailablePlayer(client, player) && player.getUUID().equals(targetUuid)) {
                return player;
            }
        }
        return null;
    }

    public static List<AbstractClientPlayer> getAvailablePlayers() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return List.of();
        }

        return client.level.players().stream()
                .filter(player -> isAvailablePlayer(client, player))
                .sorted(Comparator.comparing(
                        player -> player.getGameProfile().name(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .toList();
    }

    public static Optional<AbstractClientPlayer> findPlayerByName(String name) {
        return getAvailablePlayers().stream()
                .filter(player -> player.getGameProfile().name().equalsIgnoreCase(name))
                .findFirst();
    }

    public static void resetSilently() {
        clearState();
    }

    public static boolean isSwitchingCamera() {
        return switchingCamera;
    }

    private static void setTarget(AbstractClientPlayer target) {
        targetUuid = target.getUUID();
        targetName = target.getGameProfile().name();
        missingTargetTicks = 0;
    }

    private static void attachCamera(Minecraft client, AbstractClientPlayer target) {
        client.options.setCameraType(CameraType.FIRST_PERSON);
        setCameraEntity(client, target);
    }

    private static void setCameraEntity(Minecraft client, Entity entity) {
        switchingCamera = true;
        try {
            client.setCameraEntity(entity);
        } finally {
            switchingCamera = false;
        }
    }

    private static void blockLocalInput(Minecraft client) {
        if (client.player != null && client.player.input != BLOCKED_INPUT) {
            BLOCKED_INPUT.keyPresses = Input.EMPTY;
            client.player.input = BLOCKED_INPUT;
        }
    }

    private static boolean isValidTarget(Minecraft client, AbstractClientPlayer target) {
        return client.player != null
                && client.level != null
                && target != null
                && target != client.player
                && client.level.players().contains(target)
                && isAvailablePlayer(client, target);
    }

    private static boolean isAvailablePlayer(Minecraft client, AbstractClientPlayer player) {
        if (player == null
                || player == client.player
                || player.isRemoved()
                || player.level() != client.level
                || player.getGameProfile() == null) {
            return false;
        }

        String name = player.getGameProfile().name();
        return name != null && !name.isBlank();
    }

    private static boolean canRestoreEntity(Minecraft client, Entity entity) {
        return entity != null && !entity.isRemoved() && entity.level() == client.level;
    }

    private static void sendMessage(Component message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendSystemMessage(message);
        }
    }

    private static void clearState() {
        active = false;
        targetUuid = null;
        targetName = null;
        previousCameraEntity = null;
        previousCameraType = null;
        observedLevel = null;
        localPlayerAtStart = null;
        missingTargetTicks = 0;
        switchingCamera = false;
    }

    public enum StopReason {
        MANUAL,
        TARGET_LOST,
        DISCONNECT,
        LOCAL_PLAYER_MISSING,
        WORLD_CHANGED
    }
}
