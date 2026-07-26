package io.github.chychyndr.speccam.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import io.github.chychyndr.speccam.SpecCamManager;

import java.util.Optional;

public final class SpecCamCommands {
    private SpecCamCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(
                        ClientCommands.literal("speccam")
                                .executes(SpecCamCommands::showHelp)
                                .then(ClientCommands.literal("stop")
                                        .executes(SpecCamCommands::stop))
                                .then(ClientCommands.literal("next")
                                        .executes(context -> cycle(context, 1)))
                                .then(ClientCommands.literal("previous")
                                        .executes(context -> cycle(context, -1)))
                                .then(ClientCommands.literal("list")
                                        .executes(SpecCamCommands::list))
                                .then(ClientCommands.literal("status")
                                        .executes(SpecCamCommands::status))
                                .then(ClientCommands.argument("player", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                SpecCamManager.getAvailablePlayers().stream()
                                                        .map(player -> player.getGameProfile().name()),
                                                builder
                                        ))
                                        .executes(SpecCamCommands::observe))
                )
        );
    }

    private static int showHelp(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.translatable("speccam.command.help"));
        return status(context);
    }

    private static int observe(CommandContext<FabricClientCommandSource> context) {
        String name = StringArgumentType.getString(context, "player");
        FabricClientCommandSource source = context.getSource();

        if (source.getPlayer().getGameProfile().name().equalsIgnoreCase(name)) {
            source.sendError(Component.translatable("speccam.command.cannot_observe_self"));
            return 0;
        }

        Optional<net.minecraft.client.player.AbstractClientPlayer> target =
                SpecCamManager.findPlayerByName(name);
        if (target.isEmpty()) {
            source.sendError(Component.translatable("speccam.command.player_not_found", name));
            return 0;
        }

        return SpecCamManager.start(target.get()) ? 1 : 0;
    }

    private static int stop(CommandContext<FabricClientCommandSource> context) {
        if (!SpecCamManager.isActive()) {
            context.getSource().sendFeedback(Component.translatable("speccam.command.already_stopped"));
            return 0;
        }

        SpecCamManager.stop();
        return 1;
    }

    private static int cycle(CommandContext<FabricClientCommandSource> context, int direction) {
        if (SpecCamManager.getAvailablePlayers().isEmpty()) {
            context.getSource().sendError(Component.translatable("speccam.command.no_players"));
            return 0;
        }

        return SpecCamManager.cycle(direction) ? 1 : 0;
    }

    private static int list(CommandContext<FabricClientCommandSource> context) {
        String names = String.join(", ", SpecCamManager.getAvailablePlayers().stream()
                .map(player -> player.getGameProfile().name())
                .toList());
        if (names.isEmpty()) {
            context.getSource().sendFeedback(Component.translatable("speccam.command.no_players"));
            return 0;
        }

        context.getSource().sendFeedback(Component.translatable("speccam.command.list", names));
        return 1;
    }

    private static int status(CommandContext<FabricClientCommandSource> context) {
        if (SpecCamManager.isActive()) {
            context.getSource().sendFeedback(Component.translatable(
                    "speccam.command.status.active",
                    SpecCamManager.getTargetName()
            ));
        } else {
            context.getSource().sendFeedback(Component.translatable("speccam.command.status.inactive"));
        }
        return 1;
    }
}
