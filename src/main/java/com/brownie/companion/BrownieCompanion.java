package com.brownie.companion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import com.brownie.companion.entity.BrownieEntities;
import com.brownie.companion.entity.BrownieEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Brownie Companion entry point.
 *
 * The horse is a temporary visible prototype while the custom pony entity,
 * model and renderer are being implemented.
 */
public final class BrownieCompanion implements ModInitializer {
    public static final String MOD_ID = "brownie";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final String FIRST_SPAWN_TAG = "brownie_first_spawn_done";
    private static final String COMPANION_TAG = "brownie_companion";
    private static final String STAY_TAG = "brownie_mode_stay";
    private static final String OWNER_TAG_PREFIX = "brownie_owner_";

    private static int followTickCounter = 0;

    @Override
    public void onInitialize() {
        BrownieEntities.registerAttributes();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            // Run after the player has been fully added to the server world.
            server.execute(() -> spawnForFirstJoin(player));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(BrownieCompanion::tickCompanions);

        LOGGER.info("Brownie Companion initialized.");
    }

    private static void spawnForFirstJoin(ServerPlayer player) {
        if (player.entityTags().contains(FIRST_SPAWN_TAG)) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        BrownieEntity brownie = BrownieEntities.BROWNIE.create(level, EntitySpawnReason.TRIGGERED);

        if (brownie == null) {
            LOGGER.warn("Could not create Brownie's temporary prototype for {}", player.getGameProfile().name());
            return;
        }

        BlockPos spawnPos = player.blockPosition().offset(1, 0, 1);
        brownie.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        brownie.setCustomName(Component.translatable("entity.brownie.companion"));
        brownie.setCustomNameVisible(true);
        brownie.setPersistenceRequired();
        brownie.addTag(COMPANION_TAG);
        brownie.addTag(ownerTag(player));

        if (level.addFreshEntity(brownie)) {
            player.addTag(FIRST_SPAWN_TAG);
            player.sendSystemMessage(Component.translatable("message.brownie.first_spawn"));
            LOGGER.info("Spawned Brownie prototype for {}", player.getGameProfile().name());
        } else {
            LOGGER.warn("Could not add Brownie's prototype to the world for {}", player.getGameProfile().name());
        }
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        var brownieCommand = Commands.literal("brownie");

        brownieCommand.then(Commands.literal("follow")
                .executes(context -> setStayMode(context.getSource(), false)));
        brownieCommand.then(Commands.literal("stay")
                .executes(context -> setStayMode(context.getSource(), true)));
        brownieCommand.then(Commands.literal("status")
                .executes(context -> showStatus(context.getSource())));

        dispatcher.register(brownieCommand);
    }

    private static int setStayMode(CommandSourceStack source, boolean stay) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        BrownieEntity brownie = companion.get();
        if (stay) {
            brownie.addTag(STAY_TAG);
            brownie.setNoAi(true);
            brownie.getNavigation().stop();
            source.sendSuccess(() -> Component.translatable("message.brownie.mode.stay"), false);
        } else {
            brownie.removeTag(STAY_TAG);
            brownie.setNoAi(false);
            source.sendSuccess(() -> Component.translatable("message.brownie.mode.follow"), false);
        }
        return 1;
    }

    private static int showStatus(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        boolean staying = companion.get().entityTags().contains(STAY_TAG);
        source.sendSuccess(
                () -> Component.translatable(staying
                        ? "message.brownie.status.stay"
                        : "message.brownie.status.follow"),
                false
        );
        return 1;
    }

    private static void tickCompanions(MinecraftServer server) {
        if (++followTickCounter < 10) {
            return;
        }
        followTickCounter = 0;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Optional<BrownieEntity> companion = findCompanion(player);
            if (companion.isEmpty()) {
                continue;
            }

            BrownieEntity brownie = companion.get();
            if (brownie.entityTags().contains(STAY_TAG)) {
                brownie.getNavigation().stop();
                continue;
            }

            double distanceSquared = brownie.distanceToSqr(player);
            if (distanceSquared > 16.0D) {
                brownie.getNavigation().moveTo(player, 1.1D);
            } else {
                brownie.getNavigation().stop();
            }
        }
    }

    private static Optional<BrownieEntity> findCompanion(ServerPlayer player) {
        String ownerTag = ownerTag(player);
        ServerLevel level = (ServerLevel) player.level();
        return level.getEntitiesOfClass(
                BrownieEntity.class,
                player.getBoundingBox().inflate(128.0D),
                entity -> entity.entityTags().contains(COMPANION_TAG)
                        && entity.entityTags().contains(ownerTag)
        ).stream().findFirst();
    }

    private static String ownerTag(ServerPlayer player) {
        return OWNER_TAG_PREFIX + player.getUUID();
    }
}
