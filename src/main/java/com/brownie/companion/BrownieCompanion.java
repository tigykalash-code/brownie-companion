package com.brownie.companion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.brownie.companion.entity.BrownieEntities;
import com.brownie.companion.entity.BrownieEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Brownie Companion entry point.
 *
 * Brownie has a custom model, three coats, a personal bag, moods and a persistent bond system.
 */
public final class BrownieCompanion implements ModInitializer {
    public static final String MOD_ID = "brownie";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final String FIRST_SPAWN_TAG = "brownie_first_spawn_done";
    private static final String COMPANION_TAG = "brownie_companion";
    private static final String OWNER_TAG_PREFIX = "brownie_owner_";

    private static int followTickCounter = 0;

    @Override
    public void onInitialize() {
        BrownieEntities.registerAttributes();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            server.execute(() -> spawnForFirstJoin(player));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!(entity instanceof BrownieEntity brownie) || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }

            ItemStack heldItem = player.getItemInHand(hand);
            int treatValue = getTreatValue(heldItem);

            if (world.isClientSide()) {
                return heldItem.isEmpty() || treatValue > 0 || heldItem.is(Items.BRUSH)
                        || heldItem.is(Items.SLIME_BALL)
                        ? InteractionResult.SUCCESS
                        : InteractionResult.PASS;
            }

            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }

            if (!brownie.isOwnedBy(serverPlayer)) {
                if (heldItem.isEmpty() || treatValue > 0 || heldItem.is(Items.BRUSH)
                        || heldItem.is(Items.SLIME_BALL)) {
                    serverPlayer.sendSystemMessage(Component.translatable("message.brownie.not_owner"));
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }

            if (heldItem.is(Items.BRUSH)) {
                groomBrownie(serverPlayer, brownie);
                return InteractionResult.SUCCESS;
            }

            if (heldItem.is(Items.SLIME_BALL)) {
                serverPlayer.sendSystemMessage(Component.translatable(
                        brownie.startFetchGame(serverPlayer)
                                ? "message.brownie.play.started" : "message.brownie.play.unavailable"));
                return InteractionResult.SUCCESS;
            }

            if (treatValue > 0) {
                feedBrownie(serverPlayer, brownie, heldItem, treatValue);
                return InteractionResult.SUCCESS;
            }

            if (!heldItem.isEmpty()) {
                return InteractionResult.PASS;
            }

            if (player.isShiftKeyDown()) {
                boolean stay = !brownie.isStaying();
                applyMode(brownie, stay);
                brownie.setMood(BrownieEntity.MOOD_HAPPY);
                serverPlayer.sendSystemMessage(Component.translatable(
                        stay ? "message.brownie.mode.stay" : "message.brownie.mode.follow"
                ));
            } else {
                brownie.setMood(BrownieEntity.MOOD_HAPPY);
                brownie.openStorage(serverPlayer);
            }

            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(BrownieCompanion::tickCompanions);
        LOGGER.info("Brownie Companion initialized.");
    }

    /**
     * Feed values are deliberately small so the relationship grows over multiple interactions.
     */
    private static int getTreatValue(ItemStack stack) {
        if (stack.is(Items.GOLDEN_CARROT)) return 8;
        if (stack.is(Items.APPLE)) return 5;
        if (stack.is(Items.SUGAR)) return 4;
        if (stack.is(Items.CARROT)) return 3;
        if (stack.is(Items.WHEAT)) return 2;
        return 0;
    }

    private static void groomBrownie(ServerPlayer player, BrownieEntity brownie) {
        if (brownie.getCleanliness() >= 100) {
            player.sendSystemMessage(Component.translatable("message.brownie.clean.max"));
            return;
        }
        if (!brownie.startGrooming(player)) {
            player.sendSystemMessage(Component.translatable("message.brownie.grooming.wait"));
            return;
        }

        brownie.setCleanliness(brownie.getCleanliness() + 25);
        brownie.increaseBond(1);
        player.sendSystemMessage(Component.translatable(
                "message.brownie.groomed", brownie.getCleanliness()
        ));
    }

    private static void feedBrownie(ServerPlayer player, BrownieEntity brownie,
                                    ItemStack heldItem, int treatValue) {
        if (brownie.getBond() >= BrownieEntity.MAX_BOND) {
            player.sendSystemMessage(Component.translatable("message.brownie.bond.max"));
            return;
        }

        int previousStage = brownie.getBondStage();
        boolean favoriteTreat = brownie.isFavoriteTreat(heldItem);
        int bondGain = favoriteTreat ? treatValue + Math.max(2, treatValue / 2) : treatValue;
        int gained = brownie.increaseBond(bondGain);
        if (gained <= 0) {
            player.sendSystemMessage(Component.translatable("message.brownie.bond.max"));
            return;
        }

        if (!player.getAbilities().instabuild) {
            heldItem.shrink(1);
        }

        brownie.setMood(BrownieEntity.MOOD_HAPPY);
        Component stageName = getBondStageName(brownie);
        String messageKey = brownie.getBondStage() > previousStage
                ? "message.brownie.bond.levelup"
                : favoriteTreat ? "message.brownie.feed.favorite" : "message.brownie.feed";

        player.sendSystemMessage(Component.translatable(
                messageKey, brownie.getBond(), stageName
        ));
    }

    private static Component getBondStageName(BrownieEntity brownie) {
        return Component.translatable("message.brownie.bond.stage." + brownie.getBondStage());
    }

    private static void spawnForFirstJoin(ServerPlayer player) {
        if (player.entityTags().contains(FIRST_SPAWN_TAG)) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        BrownieEntity brownie = BrownieEntities.BROWNIE.create(level, EntitySpawnReason.TRIGGERED);

        if (brownie == null) {
            LOGGER.warn("Could not create Brownie for {}", player.getGameProfile().name());
            return;
        }

        BlockPos spawnPos = player.blockPosition().offset(1, 0, 1);
        brownie.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        brownie.setCustomName(Component.translatable("entity.brownie.companion"));
        brownie.setCustomNameVisible(true);
        brownie.setPersistenceRequired();
        brownie.addTag(COMPANION_TAG);
        brownie.addTag(ownerTag(player));
        brownie.setOwner(player.getUUID());
        brownie.assignRandomPersonality();
        brownie.setStaying(false);
        brownie.setCoatStyle(0);
        brownie.setMood(BrownieEntity.MOOD_CURIOUS);
        brownie.setBond(0);
        brownie.setFavoriteTreat(brownie.getRandom().nextInt(BrownieEntity.FAVORITE_TREAT_COUNT));

        if (level.addFreshEntity(brownie)) {
            player.addTag(FIRST_SPAWN_TAG);
            player.sendSystemMessage(Component.translatable("message.brownie.first_spawn"));
            LOGGER.info("Spawned Brownie for {}", player.getGameProfile().name());
        } else {
            LOGGER.warn("Could not add Brownie to the world for {}", player.getGameProfile().name());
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
        brownieCommand.then(Commands.literal("mood")
                .executes(context -> showMood(context.getSource())));
        brownieCommand.then(Commands.literal("bond")
                .executes(context -> showBond(context.getSource())));
        brownieCommand.then(Commands.literal("call")
                .executes(context -> callBrownie(context.getSource())));
        brownieCommand.then(Commands.literal("bag")
                .executes(context -> openBag(context.getSource())));
        brownieCommand.then(Commands.literal("coat")
                .then(Commands.literal("default")
                        .executes(context -> setCoatStyle(context.getSource(), 0)))
                .then(Commands.literal("winter")
                        .executes(context -> setCoatStyle(context.getSource(), 1)))
                .then(Commands.literal("autumn")
                        .executes(context -> setCoatStyle(context.getSource(), 2))));

        dispatcher.register(brownieCommand);
    }

    private static int setCoatStyle(CommandSourceStack source, int style) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        companion.get().setCoatStyle(style);
        String key = switch (style) {
            case 1 -> "message.brownie.coat.winter";
            case 2 -> "message.brownie.coat.autumn";
            default -> "message.brownie.coat.default";
        };
        source.sendSuccess(() -> Component.translatable(key), false);
        return 1;
    }

    private static int setStayMode(CommandSourceStack source, boolean stay) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        applyMode(companion.get(), stay);
        source.sendSuccess(
                () -> Component.translatable(stay
                        ? "message.brownie.mode.stay"
                        : "message.brownie.mode.follow"),
                false
        );
        return 1;
    }

    private static int openBag(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        companion.get().openStorage(player);
        return 1;
    }

    private static int showMood(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        String key = switch (companion.get().getMood()) {
            case BrownieEntity.MOOD_CURIOUS -> "message.brownie.mood.curious";
            case BrownieEntity.MOOD_HAPPY -> "message.brownie.mood.happy";
            case BrownieEntity.MOOD_SLEEPY -> "message.brownie.mood.sleepy";
            default -> "message.brownie.mood.calm";
        };
        source.sendSuccess(() -> Component.translatable(key), false);
        return 1;
    }

    private static int showBond(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        BrownieEntity brownie = companion.get();
        source.sendSuccess(() -> Component.translatable(
                "message.brownie.bond.current",
                brownie.getBond(),
                getBondStageName(brownie)
        ), false);
        return 1;
    }

    private static void applyMode(BrownieEntity brownie, boolean stay) {
        brownie.setStaying(stay);
        if (stay) {
            brownie.getNavigation().stop();
        }
    }

    private static int callBrownie(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        BrownieEntity brownie = companion.get();
        ServerLevel level = (ServerLevel) player.level();
        BlockPos origin = player.blockPosition();
        BlockPos[] candidates = {
                origin.offset(1, 0, 0),
                origin.offset(-1, 0, 0),
                origin.offset(0, 0, 1),
                origin.offset(0, 0, -1)
        };

        for (BlockPos candidate : candidates) {
            double x = candidate.getX() + 0.5;
            double y = candidate.getY();
            double z = candidate.getZ() + 0.5;
            AABB destinationBox = brownie.getBoundingBox().move(
                    x - brownie.getX(),
                    y - brownie.getY(),
                    z - brownie.getZ()
            );

            if (level.noCollision(brownie, destinationBox)) {
                brownie.teleportTo(x, y, z);
                applyMode(brownie, false);
                brownie.setMood(BrownieEntity.MOOD_HAPPY);
                source.sendSuccess(() -> Component.translatable("message.brownie.call"), false);
                return 1;
            }
        }

        source.sendFailure(Component.translatable("message.brownie.call_blocked"));
        return 0;
    }

    private static int showStatus(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<BrownieEntity> companion = findCompanion(player);

        if (companion.isEmpty()) {
            source.sendFailure(Component.translatable("message.brownie.not_found"));
            return 0;
        }

        source.sendSuccess(
                () -> Component.translatable(companion.get().isStaying()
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
            double distanceSquared = brownie.distanceToSqr(player);

            if (brownie.isNightTime()) {
                brownie.setMood(BrownieEntity.MOOD_SLEEPY);
                brownie.setPlayful(false);
            } else if (!brownie.isExploring() && !brownie.isObservingPlants()
                    && brownie.tickCount % 200 == 0) {
                if (distanceSquared < 36.0D) {
                    brownie.setMood(BrownieEntity.MOOD_HAPPY);
                } else if (distanceSquared < 144.0D) {
                    brownie.setMood(BrownieEntity.MOOD_CURIOUS);
                } else {
                    brownie.setMood(brownie.getRandom().nextInt(4));
                }
            }

            brownie.reactToOwner(player);
            brownie.tickHabitatPreference(player);

            if (brownie.isGrooming()) {
                brownie.getNavigation().stop();
                continue;
            }

            if (brownie.tickFetchGame(player)) {
                continue;
            }
            if (brownie.tickTrick(player)) {
                continue;
            }

            // During a thunderstorm, Brownie prefers to stay close to the owner.
            // A strong bond turns that anxious moment into a calmer one nearby.
            if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_THUNDER
                    && !brownie.isStaying()) {
                if (distanceSquared > 9.0D) {
                    brownie.getNavigation().moveTo(player, 1.25D);
                    brownie.setMood(BrownieEntity.MOOD_CURIOUS);
                } else {
                    brownie.getNavigation().stop();
                    brownie.getLookControl().setLookAt(player, 30.0F, 20.0F);
                    if (brownie.getBond() >= 50) {
                        brownie.setMood(BrownieEntity.MOOD_HAPPY);
                    } else {
                        brownie.setMood(BrownieEntity.MOOD_CURIOUS);
                    }
                }
                continue;
            }

            if (brownie.tickShelter(player) || brownie.trySeekShelter(player)) {
                continue;
            }

            if (brownie.isStaying()) {
                brownie.stopExploration();
                brownie.stopPlantObservation();
                brownie.setPlayful(false);
                continue;
            }

            if (brownie.tickDayRest(player) || brownie.tryStartDayRest(player)) {
                continue;
            }

            double stopDistanceSquared = brownie.getFollowStopDistanceSquared();
            double followSpeed = brownie.getBond() >= 50 ? 1.15D : 1.1D;

            if (brownie.isExploring() && brownie.tickExploration(player)) {
                continue;
            }
            if (brownie.tickPlantObservation(player)) {
                continue;
            }
            if (brownie.tryObserveNearbyPlants(player)) {
                continue;
            }
            if (brownie.tryVisitFavoriteRestSpot(player)) {
                continue;
            }
            if (!brownie.isPlayful()) {
                brownie.tryStartPlayfulMoment(player);
            }
            brownie.tryRequestPlay(player);

            double lookRangeSquared = brownie.getBond() >= 50 ? 144.0D : 64.0D;
            if (distanceSquared < lookRangeSquared
                    && brownie.tickCount % 40 == 0
                    && brownie.getRandom().nextInt(3) == 0) {
                brownie.getLookControl().setLookAt(player, 30.0F, 20.0F);
            }

            if (distanceSquared > stopDistanceSquared) {
                brownie.getNavigation().moveTo(player, followSpeed);
            } else if (!brownie.tryStartExploration(player)) {
                brownie.getNavigation().stop();
            }
        }
    }

    private static Optional<BrownieEntity> findCompanion(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        return level.getEntitiesOfClass(
                BrownieEntity.class,
                player.getBoundingBox().inflate(512.0D),
                entity -> entity.entityTags().contains(COMPANION_TAG)
                        && entity.isOwnedBy(player)
        ).stream().findFirst();
    }

    private static String ownerTag(ServerPlayer player) {
        return OWNER_TAG_PREFIX + player.getUUID();
    }
}
