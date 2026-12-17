package com.vibe.abilitycraft.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.vibe.abilitycraft.PlayerProgress;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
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
                .then(literal("xp")
                        .then(argument("player", EntityArgument.player())
                                .then(argument("levels", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                            int levels = IntegerArgumentType.getInteger(context, "levels");
                                            player.giveExperienceLevels(levels);
                                            context.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.abilitycraft.xp_given", levels, player.getName()), true);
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
                .then(literal("spawnnpc")
                        .executes(context -> spawnNpcs(context.getSource(), 1))
                        .then(argument("count", IntegerArgumentType.integer(1, 20))
                                .executes(context -> spawnNpcs(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "count")))))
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
                                            "command.abilitycraft.info", player.getName(), player.experienceLevel,
                                            progress.getUnlocked().size(), Fundamental.values().length), false);
                                    progress.getAbilities().forEach(combo -> sendAbility(combo, context.getSource()));
                                    return 1;
                                }))));
    }

    private static void sendAbility(String combo, CommandSourceStack source) {
        AbilityResolver.resolve(combo).ifPresent(ability ->
                source.sendSuccess(() -> Component.literal("- ").append(AbilityNames.displayName(ability)), false));
    }

    private static int spawnNpcs(CommandSourceStack source, int count) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        net.minecraft.server.level.ServerLevel level = player.serverLevel();
        net.minecraft.util.RandomSource random = level.random;
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            com.vibe.abilitycraft.ability.AbilityNpc npc =
                    com.vibe.abilitycraft.AbilityCraft.ABILITY_NPC.get().create(level);
            if (npc == null) {
                continue;
            }
            double x = player.getX() + (random.nextDouble() - 0.5) * 8.0;
            double z = player.getZ() + (random.nextDouble() - 0.5) * 8.0;
            net.minecraft.core.BlockPos ground = level.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    net.minecraft.core.BlockPos.containing(x, player.getY(), z));
            npc.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5,
                    random.nextFloat() * 360.0F, 0.0F);
            npc.setCustomName(Component.translatable("entity.abilitycraft.ability_npc"));
            level.addFreshEntity(npc);
            spawned++;
        }
        final int spawnedFinal = spawned;
        source.sendSuccess(() -> Component.translatable(
                "command.abilitycraft.npc_spawned", spawnedFinal, player.getName()), true);
        return spawnedFinal;
    }
}
