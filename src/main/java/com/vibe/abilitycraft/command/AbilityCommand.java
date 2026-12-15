package com.vibe.abilitycraft.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.vibe.abilitycraft.PlayerProgress;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.network.ModNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class AbilityCommand {

    private AbilityCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("abilitycraft")
                .requires(source -> source.hasPermission(2))
                .then(literal("points")
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", IntegerArgumentType.integer(0))
                                        .executes(context -> {
                                            ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            PlayerProgress progress = PlayerProgress.load(player);
                                            progress.setPoints(amount);
                                            progress.save(player);
                                            ModNetwork.syncTo(player);
                                            context.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.abilitycraft.points_set", player.getName(), amount), true);
                                            return 1;
                                        }))))
                .then(literal("givepoints")
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            PlayerProgress progress = PlayerProgress.load(player);
                                            progress.addPoints(amount);
                                            progress.save(player);
                                            ModNetwork.syncTo(player);
                                            context.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.abilitycraft.points_added", amount, player.getName()), true);
                                            return 1;
                                        }))))
                .then(literal("unlockall")
                        .then(argument("player", EntityArgument.player())
                                .executes(context -> {
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    PlayerProgress progress = PlayerProgress.load(player);
                                    for (Fundamental fundamental : Fundamental.values()) {
                                        progress.unlock(fundamental);
                                    }
                                    progress.save(player);
                                    ModNetwork.syncTo(player);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            "command.abilitycraft.unlocked_all", player.getName()), true);
                                    return 1;
                                })))
                .then(literal("reset")
                        .then(argument("player", EntityArgument.player())
                                .executes(context -> {
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    PlayerProgress progress = new PlayerProgress();
                                    progress.save(player);
                                    ModNetwork.syncTo(player);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            "command.abilitycraft.reset", player.getName()), true);
                                    return 1;
                                })))
                .then(literal("info")
                        .then(argument("player", EntityArgument.player())
                                .executes(context -> {
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    PlayerProgress progress = PlayerProgress.load(player);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            "command.abilitycraft.info", player.getName(), progress.getPoints(),
                                            progress.getUnlocked().size(), Fundamental.values().length), false);
                                    progress.getAbilities().forEach(combo -> sendAbility(combo, context.getSource()));
                                    return 1;
                                }))));
    }

    private static void sendAbility(String combo, CommandSourceStack source) {
        com.vibe.abilitycraft.ability.AbilityResolver.resolve(combo).ifPresent(ability ->
                source.sendSuccess(() -> Component.literal("- ").append(AbilityNames.displayName(ability)), false));
    }
}
