package com.brownie.companion.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.brownie.companion.menu.BrownieControlMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

/**
 * Brownie's entity-owned storage, persistent identity and synchronized personality/bond.
 */
public final class BrownieEntity extends Horse {
    private static final int STORAGE_SIZE = 27;
    private static final String LEGACY_STAY_TAG = "brownie_mode_stay";
    public static final int MAX_BOND = 100;
    public static final int FAVORITE_TREAT_COUNT = 5;
    public static final int PERSONALITY_CURIOUS = 0;
    public static final int PERSONALITY_PLAYFUL = 1;
    public static final int PERSONALITY_SLEEPY = 2;
    public static final int PERSONALITY_CAUTIOUS = 3;
    public static final int PERSONALITY_AFFECTIONATE = 4;
    public static final int PERSONALITY_COUNT = 5;
    public static final int HABITAT_UNDECIDED = -1;
    public static final int HABITAT_FOREST = 0;
    public static final int HABITAT_FLOWER_FIELDS = 1;
    public static final int HABITAT_SNOWY = 2;
    public static final int HABITAT_WATERSIDE = 3;
    public static final int HABITAT_OPEN_FIELDS = 4;
    public static final int HABITAT_COUNT = 5;
    private static final int HABITAT_MEMORY_TICKS = 2400;

    private static final EntityDataAccessor<Integer> DATA_COAT_STYLE =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOOD =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOND =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FAVORITE_TREAT =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PERSONALITY =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CLEANLINESS =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_GROOMING =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_WEATHER_REACTION =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SHELTERING =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DAY_RESTING =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int WEATHER_CLEAR = 0;
    public static final int WEATHER_RAIN = 1;
    public static final int WEATHER_THUNDER = 2;
    public static final int WEATHER_SNOW = 3;
    private static final EntityDataAccessor<Boolean> DATA_PLAYFUL =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TRICK =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PLAY_REQUEST =
            SynchedEntityData.defineId(BrownieEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int TRICK_NONE = 0;
    public static final int TRICK_BOW = 1;
    public static final int TRICK_TWIRL = 2;
    public static final int TRICK_HOP = 3;
    public static final int TRICK_NOD = 4;

    public static final int MOOD_CALM = 0;
    public static final int MOOD_CURIOUS = 1;
    public static final int MOOD_HAPPY = 2;
    public static final int MOOD_SLEEPY = 3;

    private UUID ownerUuid;
    private boolean staying;
    private final SimpleContainer storage;

    // Runtime-only proximity state; it is recalculated after joining a world.
    private double lastOwnerDistanceSquared = Double.NaN;
    private int lastGreetingTick = -1200;
    private boolean exploring;
    private int explorationTicksLeft;
    private BlockPos plantFocus;
    private int plantInterestTicks;
    private int nextPlantCheckTick;
    private int playfulTicks;
    private int nextPlayfulTick;
    private int groomingTicks;
    private int groomingCooldownTicks;
    private BlockPos shelterTarget;
    private int shelterTicksLeft;
    private int nextShelterCheckTick;
    private int dayRestTicks;
    private int nextDayRestCheckTick;
    private BlockPos dayRestStartPosition;
    private BlockPos favoriteRestSpot;
    private String favoriteRestDimension = "";
    private int favoriteRestSpotVisits;
    private int nextFavoriteRestSpotCheckTick;
    private int favoriteHabitat = HABITAT_UNDECIDED;
    private int observedHabitat = HABITAT_UNDECIDED;
    private int habitatExposureTicks;
    private int currentHabitat = HABITAT_OPEN_FIELDS;
    private int nextHabitatSampleTick;
    private static final int FETCH_IDLE = 0;
    private static final int FETCH_SEEK_BALL = 1;
    private static final int FETCH_RETURN = 2;
    private int fetchPhase = FETCH_IDLE;
    private int fetchTicksRemaining;
    private int nextFetchGameTick;
    private ItemEntity fetchBall;
    private int trickTicks;
    private int nextTrickTick;
    private int trickSequence;
    private int trickPraiseUntilTick;
    private int nextPlayRequestCheckTick;
    private int nextPlayRequestTick;
    private int playRequestUntilTick;
    private int gamesPlayed;
    private int tricksPerformed;
    private int tricksPraised;

    public BrownieEntity(EntityType<? extends Horse> type, Level level) {
        super(type, level);

        this.storage = new SimpleContainer(STORAGE_SIZE) {
            @Override
            public boolean stillValid(Player player) {
                return !BrownieEntity.this.isRemoved()
                        && BrownieEntity.this.isOwnedBy(player)
                        && BrownieEntity.this.distanceToSqr(player) < 64.0D;
            }
        };
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COAT_STYLE, 0);
        builder.define(DATA_MOOD, MOOD_CALM);
        builder.define(DATA_BOND, 0);
        builder.define(DATA_FAVORITE_TREAT, 3);
        builder.define(DATA_PERSONALITY, PERSONALITY_CURIOUS);
        builder.define(DATA_CLEANLINESS, 100);
        builder.define(DATA_GROOMING, false);
        builder.define(DATA_WEATHER_REACTION, WEATHER_CLEAR);
        builder.define(DATA_SHELTERING, false);
        builder.define(DATA_DAY_RESTING, false);
        builder.define(DATA_PLAYFUL, false);
        builder.define(DATA_TRICK, TRICK_NONE);
        builder.define(DATA_PLAY_REQUEST, false);
    }

    /**
     * Brownie's mood changes naturally over time. Night makes Brownie sleepy,
     * while daytime encourages curiosity; stronger bonds make happy moods more common.
     */
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.tickCount % 6000 == 0 && this.getCleanliness() > 0) {
                this.setCleanliness(this.getCleanliness() - 5);
            }
            if (this.groomingCooldownTicks > 0) {
                this.groomingCooldownTicks--;
            }
            if (this.tickCount % 20 == 0) {
                BlockPos weatherPosition = this.blockPosition();
                Biome.Precipitation precipitation = this.level().precipitationAt(weatherPosition);
                boolean exposedToWeather = this.level().isRaining()
                        && this.level().canSeeSky(weatherPosition);
                int weather = WEATHER_CLEAR;
                if (exposedToWeather) {
                    if (precipitation == Biome.Precipitation.SNOW) {
                        weather = WEATHER_SNOW;
                    } else if (precipitation == Biome.Precipitation.RAIN) {
                        weather = this.level().isThundering() ? WEATHER_THUNDER : WEATHER_RAIN;
                    }
                }
                this.entityData.set(DATA_WEATHER_REACTION, weather);
                if ((weather == WEATHER_THUNDER || weather == WEATHER_SNOW) && !this.isGrooming()) {
                    this.setMood(MOOD_CURIOUS);
                }
            }
            if (this.groomingTicks > 0 && --this.groomingTicks == 0) {
                this.entityData.set(DATA_GROOMING, false);
            }
            if (this.entityData.get(DATA_PLAY_REQUEST) && this.tickCount >= this.playRequestUntilTick) {
                this.entityData.set(DATA_PLAY_REQUEST, false);
            }
        }
        if (!this.level().isClientSide() && this.playfulTicks > 0 && --this.playfulTicks == 0) {
            this.setPlayful(false);
        }
        if (this.level().isClientSide() || this.tickCount % 600 != 0) {
            return;
        }

        if (this.isNightTime()) {
            this.setMood(MOOD_SLEEPY);
            return;
        }

        int happyChance = this.getBond() >= 75 ? 35 : this.getBond() >= 50 ? 25 : 10;
        happyChance += switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> 15;
            case PERSONALITY_AFFECTIONATE -> 20;
            case PERSONALITY_CURIOUS -> 5;
            case PERSONALITY_SLEEPY -> -10;
            case PERSONALITY_CAUTIOUS -> -8;
            default -> 0;
        };
        if (this.isInFavoriteHabitat()) {
            happyChance += 10;
        }
        happyChance = Math.max(2, Math.min(80, happyChance));
        int roll = this.getRandom().nextInt(100);
        if (roll < happyChance) {
            this.setMood(MOOD_HAPPY);
        } else if (roll < 70) {
            this.setMood(MOOD_CURIOUS);
        } else {
            this.setMood(MOOD_CALM);
        }
    }

    /**
     * React when the owner walks back into close range. The cooldown prevents
     * repeated greetings while the owner is moving around Brownie.
     */
    public void reactToOwner(Player owner) {
        if (owner.level() != this.level()) {
            this.lastOwnerDistanceSquared = Double.NaN;
            return;
        }

        double distanceSquared = this.distanceToSqr(owner);
        boolean approaching = Double.isFinite(this.lastOwnerDistanceSquared)
                && this.lastOwnerDistanceSquared > 36.0D
                && distanceSquared <= 16.0D;
        boolean greetingReady = this.tickCount - this.lastGreetingTick >= 600;

        if (approaching && greetingReady && !this.isStaying() && !this.isExploring()) {
            this.lastGreetingTick = this.tickCount;
            this.setMood(MOOD_HAPPY);
            this.getLookControl().setLookAt(owner, 35.0F, 25.0F);

            int greetingBond = this.getPersonality() == PERSONALITY_AFFECTIONATE ? 25 : 50;
            if (this.getBond() >= greetingBond) {
                owner.sendSystemMessage(Component.translatable("message.brownie.greeting.friend"));
            }
        }

        this.lastOwnerDistanceSquared = distanceSquared;
    }

    public void setOwner(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public boolean isOwnedBy(Player player) {
        if (this.ownerUuid != null) {
            return this.ownerUuid.equals(player.getUUID());
        }
        return player.getUUID().toString().equals(extractOwnerFromTags());
    }

    private String extractOwnerFromTags() {
        final String prefix = "brownie_owner_";
        return this.entityTags().stream()
                .filter(tag -> tag.startsWith(prefix))
                .map(tag -> tag.substring(prefix.length()))
                .findFirst()
                .orElse("");
    }

    public boolean isStaying() {
        return this.staying;
    }

    public void setStaying(boolean staying) {
        this.staying = staying;
        this.setNoAi(staying);
        if (staying) {
            this.stopExploration();
            this.stopPlantObservation();
            this.stopSeekingShelter();
            this.stopDayRest();
            this.cancelFetchGame();
            this.cancelTrick();
            this.entityData.set(DATA_PLAY_REQUEST, false);
            this.setPlayful(false);
            this.addTag(LEGACY_STAY_TAG);
        } else {
            this.removeTag(LEGACY_STAY_TAG);
        }
    }

    /** True during the normal night hours used by Brownie's rest routine. */
    public boolean isNightTime() {
        long timeOfDay = Math.floorMod(this.level().getDefaultClockTime(), 24000L);
        return timeOfDay >= 13000L && timeOfDay < 23000L;
    }

    public boolean isExploring() {
        return this.exploring;
    }

    /**
     * Starts a short, low-speed stroll around the owner. The destination is kept
     * deliberately close; vanilla path navigation chooses a reachable route.
     */
    public boolean tryStartExploration(Player owner) {
        int explorationChance = switch (this.getPersonality()) {
            case PERSONALITY_CURIOUS -> 60;
            case PERSONALITY_PLAYFUL -> 45;
            case PERSONALITY_SLEEPY -> 12;
            case PERSONALITY_CAUTIOUS -> 15;
            case PERSONALITY_AFFECTIONATE -> 25;
            default -> 30;
        };
        if (this.isInFavoriteHabitat()) {
            explorationChance = Math.min(85, explorationChance + 8);
        }
        if (this.isStaying() || this.isNightTime()
                || this.distanceToSqr(owner) > 16.0D
                || this.tickCount % 240 != 0
                || this.getRandom().nextInt(100) >= explorationChance) {
            return false;
        }

        int radius = this.getBond() >= 75 ? 4 : this.getBond() >= 25 ? 3 : 2;
        if (this.getPersonality() == PERSONALITY_CURIOUS) radius = Math.min(5, radius + 1);
        if (this.getPersonality() == PERSONALITY_CAUTIOUS
                || this.getPersonality() == PERSONALITY_SLEEPY) radius = 2;
        if (this.getPersonality() == PERSONALITY_AFFECTIONATE) radius = Math.min(radius, 3);
        for (int attempt = 0; attempt < 4; attempt++) {
            int dx = this.getRandom().nextInt(radius * 2 + 1) - radius;
            int dz = this.getRandom().nextInt(radius * 2 + 1) - radius;
            if (dx == 0 && dz == 0) {
                continue;
            }

            double targetX = Math.floor(this.getX()) + dx + 0.5D;
            double targetZ = Math.floor(this.getZ()) + dz + 0.5D;
            if (this.getNavigation().moveTo(targetX, this.getY(), targetZ, 0.72D)) {
                this.exploring = true;
                this.explorationTicksLeft = switch (this.getPersonality()) {
                    case PERSONALITY_CURIOUS -> 20;
                    case PERSONALITY_PLAYFUL -> 18;
                    case PERSONALITY_SLEEPY, PERSONALITY_CAUTIOUS -> 10;
                    default -> 14;
                };
                this.setMood(MOOD_CURIOUS);
                return true;
            }
        }
        return false;
    }

    /**
     * Keeps an exploration stroll active briefly, but cancels it if the owner
     * leaves the area, bedtime begins, or the path finishes.
     */
    public boolean tickExploration(Player owner) {
        if (!this.exploring) {
            return false;
        }

        this.explorationTicksLeft--;
        if (this.isStaying() || this.isNightTime()
                || this.distanceToSqr(owner) > 64.0D
                || this.explorationTicksLeft <= 0
                || this.getNavigation().isDone()) {
            this.stopExploration();
            return false;
        }
        return true;
    }

    public void stopExploration() {
        this.exploring = false;
        this.explorationTicksLeft = 0;
        this.getNavigation().stop();
    }

    public boolean isObservingPlants() {
        return this.plantFocus != null && this.plantInterestTicks > 0;
    }

    /** Briefly pauses to look at nearby flowers or grass. */
    public boolean tryObserveNearbyPlants(Player owner) {
        int plantInterestChance = switch (this.getPersonality()) {
            case PERSONALITY_CURIOUS -> 65;
            case PERSONALITY_PLAYFUL -> 40;
            case PERSONALITY_SLEEPY -> 15;
            case PERSONALITY_CAUTIOUS -> 20;
            case PERSONALITY_AFFECTIONATE -> 35;
            default -> 33;
        };
        if (this.isInFavoriteHabitat()) {
            plantInterestChance = Math.min(80, plantInterestChance + 10);
        }
        if (this.isStaying() || this.isNightTime() || this.isExploring()
                || this.distanceToSqr(owner) > 64.0D
                || this.tickCount < this.nextPlantCheckTick
                || this.tickCount % 100 != 0
                || this.getRandom().nextInt(100) >= plantInterestChance) {
            return false;
        }

        BlockPos origin = this.blockPosition();
        BlockPos closest = null;
        int closestDistance = Integer.MAX_VALUE;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos candidate = origin.offset(dx, dy, dz);
                    var state = this.level().getBlockState(candidate);
                    boolean plant = state.is(BlockTags.FLOWERS)
                            || state.is(Blocks.SHORT_GRASS)
                            || state.is(Blocks.TALL_GRASS)
                            || state.is(Blocks.FERN);
                    if (!plant) {
                        continue;
                    }
                    int distance = dx * dx + dz * dz + dy * dy * 3;
                    if (distance < closestDistance) {
                        closest = candidate;
                        closestDistance = distance;
                    }
                }
            }
        }

        if (closest == null) {
            return false;
        }

        this.plantFocus = closest;
        this.plantInterestTicks = this.getPersonality() == PERSONALITY_CURIOUS ? 12
                : this.getPersonality() == PERSONALITY_SLEEPY ? 5 : 8;
        this.nextPlantCheckTick = this.tickCount + switch (this.getPersonality()) {
            case PERSONALITY_CURIOUS -> 180;
            case PERSONALITY_PLAYFUL -> 240;
            case PERSONALITY_SLEEPY -> 420;
            case PERSONALITY_CAUTIOUS -> 360;
            default -> 300;
        };
        this.setMood(MOOD_CURIOUS);
        this.getLookControl().setLookAt(
                closest.getX() + 0.5D, closest.getY() + 0.5D, closest.getZ() + 0.5D,
                35.0F, 25.0F
        );
        return true;
    }

    /** Returns true while Brownie is focused on a plant for a few seconds. */
    public boolean tickPlantObservation(Player owner) {
        if (this.plantFocus == null) {
            return false;
        }
        if (this.isStaying() || this.isNightTime()
                || this.distanceToSqr(owner) > 100.0D
                || --this.plantInterestTicks <= 0) {
            this.stopPlantObservation();
            return false;
        }

        this.getLookControl().setLookAt(
                this.plantFocus.getX() + 0.5D,
                this.plantFocus.getY() + 0.5D,
                this.plantFocus.getZ() + 0.5D,
                35.0F, 25.0F
        );
        return true;
    }

    public void stopPlantObservation() {
        this.plantFocus = null;
        this.plantInterestTicks = 0;
    }

    public boolean isSeekingShelter() {
        return this.entityData.get(DATA_SHELTERING);
    }

    /**
     * Finds a nearby walkable position beneath a roof when rain or snow reaches
     * Brownie. The search stays close to the owner and is rate-limited.
     */
    public boolean trySeekShelter(Player owner) {
        int weather = this.getWeatherReaction();
        if (this.isStaying() || this.isGrooming()
                || (weather != WEATHER_RAIN && weather != WEATHER_SNOW)
                || !this.level().canSeeSky(this.blockPosition().above())
                || this.distanceToSqr(owner) > 256.0D
                || this.tickCount < this.nextShelterCheckTick) {
            return false;
        }

        this.nextShelterCheckTick = this.tickCount + 160;
        BlockPos origin = this.blockPosition();
        BlockPos closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos candidate = origin.offset(dx, dy, dz);
                    if (!this.level().getBlockState(candidate).isAir()
                            || !this.level().getBlockState(candidate.above()).isAir()
                            || this.level().canSeeSky(candidate.above())) {
                        continue;
                    }

                    double distance = dx * dx + dz * dz + dy * dy * 2.0D;
                    if (distance < closestDistance) {
                        closest = candidate;
                        closestDistance = distance;
                    }
                }
            }
        }

        if (closest == null) {
            return false;
        }

        if (!this.getNavigation().moveTo(
                closest.getX() + 0.5D, closest.getY(), closest.getZ() + 0.5D, 1.0D)) {
            return false;
        }

        this.shelterTarget = closest;
        this.shelterTicksLeft = 30;
        this.entityData.set(DATA_SHELTERING, true);
        this.setMood(MOOD_CURIOUS);
        return true;
    }

    /** Keeps the shelter walk active briefly, then resumes normal following. */
    public boolean tickShelter(Player owner) {
        if (!this.isSeekingShelter()) {
            return false;
        }

        int weather = this.getWeatherReaction();
        if (this.isStaying() || (weather != WEATHER_RAIN && weather != WEATHER_SNOW)
                || this.distanceToSqr(owner) > 256.0D) {
            this.stopSeekingShelter();
            return false;
        }

        if (this.shelterTarget != null) {
            double distance = this.distanceToSqr(
                    this.shelterTarget.getX() + 0.5D,
                    this.shelterTarget.getY(),
                    this.shelterTarget.getZ() + 0.5D);
            if (distance <= 4.0D) {
                this.getNavigation().stop();
            } else if (this.getNavigation().isDone()) {
                this.stopSeekingShelter();
                return false;
            }
        }

        if (--this.shelterTicksLeft <= 0) {
            this.stopSeekingShelter();
            return false;
        }
        return true;
    }

    public void stopSeekingShelter() {
        if (this.isSeekingShelter()) {
            this.entityData.set(DATA_SHELTERING, false);
            this.getNavigation().stop();
        }
        this.shelterTarget = null;
        this.shelterTicksLeft = 0;
    }

    public boolean isDayResting() {
        return this.entityData.get(DATA_DAY_RESTING);
    }

    /**
     * Starts a brief daytime nap when Brownie is close to the owner, calm,
     * on the ground and not dealing with bad weather or another activity.
     */
    public boolean tryStartDayRest(Player owner) {
        if (this.isStaying() || this.isNightTime() || !this.onGround()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.isGrooming() || this.isSeekingShelter()
                || this.isExploring() || this.isObservingPlants() || this.isPlayful()
                || this.distanceToSqr(owner) > 25.0D
                || this.tickCount < this.nextDayRestCheckTick) {
            return false;
        }

        this.nextDayRestCheckTick = this.tickCount + 600;
        int chance = this.getBond() >= 75 ? 35 : this.getBond() >= 50 ? 22 : 10;
        chance += switch (this.getPersonality()) {
            case PERSONALITY_SLEEPY -> 30;
            case PERSONALITY_CAUTIOUS -> 12;
            case PERSONALITY_AFFECTIONATE -> 6;
            case PERSONALITY_PLAYFUL -> -8;
            default -> 0;
        };
        chance = Math.max(4, Math.min(80, chance));
        if (this.favoriteRestSpotVisits >= 3 && this.isNearFavoriteRestSpot()) {
            chance = Math.min(80, chance + 35);
        }
        if (this.isInFavoriteHabitat()) {
            chance = Math.min(85, chance + 10);
        }
        if (this.getRandom().nextInt(100) >= chance) {
            return false;
        }

        this.dayRestTicks = 80;
        this.dayRestStartPosition = this.blockPosition();
        this.entityData.set(DATA_DAY_RESTING, true);
        this.setMood(MOOD_SLEEPY);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(owner, 20.0F, 15.0F);
        return true;
    }

    /** Keeps the short daytime rest active; the follow routine resumes afterwards. */
    public boolean tickDayRest(Player owner) {
        if (!this.isDayResting()) {
            return false;
        }

        if (this.isStaying() || this.isNightTime() || !this.onGround()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.distanceToSqr(owner) > 64.0D) {
            this.stopDayRest();
            return false;
        }

        this.getNavigation().stop();
        this.getLookControl().setLookAt(owner, 20.0F, 15.0F);
        this.dayRestTicks -= 10;
        if (this.dayRestTicks <= 0) {
            this.rememberFavoriteRestSpot(owner);
            this.stopDayRest();
            this.setMood(this.getBond() >= 50 ? MOOD_HAPPY : MOOD_CALM);
            return false;
        }
        return true;
    }

    public void stopDayRest() {
        if (this.isDayResting()) {
            this.entityData.set(DATA_DAY_RESTING, false);
        }
        this.dayRestTicks = 0;
        this.dayRestStartPosition = null;
    }

    /** Whether Brownie has a saved cozy resting place in the current dimension. */
    public boolean hasFavoriteRestSpot() {
        return this.favoriteRestSpot != null
                && this.favoriteRestDimension.equals(this.level().dimension().toString());
    }

    public BlockPos getFavoriteRestSpot() {
        return this.hasFavoriteRestSpot() ? this.favoriteRestSpot : null;
    }

    public int getFavoriteRestSpotVisits() {
        return this.hasFavoriteRestSpot() ? this.favoriteRestSpotVisits : 0;
    }

    private boolean isNearFavoriteRestSpot() {
        if (!this.hasFavoriteRestSpot()) {
            return false;
        }
        int dx = this.blockPosition().getX() - this.favoriteRestSpot.getX();
        int dy = this.blockPosition().getY() - this.favoriteRestSpot.getY();
        int dz = this.blockPosition().getZ() - this.favoriteRestSpot.getZ();
        return dx * dx + dz * dz <= 25 && Math.abs(dy) <= 2;
    }

    /** Records a spot only after a complete nap; repeated visits turn it into a favorite. */
    private void rememberFavoriteRestSpot(Player owner) {
        BlockPos restedAt = this.dayRestStartPosition != null
                ? this.dayRestStartPosition : this.blockPosition();
        String dimension = this.level().dimension().toString();
        int previousVisits = this.favoriteRestSpotVisits;
        boolean sameSpot = this.hasFavoriteRestSpot()
                && Math.abs(restedAt.getY() - this.favoriteRestSpot.getY()) <= 2
                && square(restedAt.getX() - this.favoriteRestSpot.getX())
                + square(restedAt.getZ() - this.favoriteRestSpot.getZ()) <= 25;

        if (sameSpot) {
            this.favoriteRestSpotVisits = Math.min(5, this.favoriteRestSpotVisits + 1);
        } else if (!this.hasFavoriteRestSpot() || this.favoriteRestSpotVisits < 3) {
            this.favoriteRestSpot = restedAt;
            this.favoriteRestDimension = dimension;
            this.favoriteRestSpotVisits = 1;
        }

        if (previousVisits < 3 && this.favoriteRestSpotVisits >= 3) {
            owner.sendSystemMessage(Component.translatable("message.brownie.favorite_spot.discovered"));
        }
    }

    private static int square(int value) {
        return value * value;
    }

    /** Occasionally revisits a well-loved nap spot when it is close and the owner is nearby. */
    public boolean tryVisitFavoriteRestSpot(Player owner) {
        if (!this.hasFavoriteRestSpot() || this.favoriteRestSpotVisits < 3
                || this.getBond() < 50 || this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.isGrooming() || this.isSeekingShelter() || this.isDayResting()
                || this.isExploring() || this.isObservingPlants() || this.isPlayful()
                || this.distanceToSqr(owner) > 100.0D
                || this.tickCount < this.nextFavoriteRestSpotCheckTick) {
            return false;
        }

        this.nextFavoriteRestSpotCheckTick = this.tickCount + 1200;
        double targetX = this.favoriteRestSpot.getX() + 0.5D;
        double targetY = this.favoriteRestSpot.getY();
        double targetZ = this.favoriteRestSpot.getZ() + 0.5D;
        double targetDistance = this.distanceToSqr(targetX, targetY, targetZ);
        double ownerDx = owner.getX() - targetX;
        double ownerDy = owner.getY() - targetY;
        double ownerDz = owner.getZ() - targetZ;
        double ownerDistance = ownerDx * ownerDx + ownerDy * ownerDy + ownerDz * ownerDz;
        if (targetDistance < 9.0D || targetDistance > 144.0D
                || ownerDistance > 196.0D || this.getRandom().nextInt(100) >= 35) {
            return false;
        }

        if (!this.getNavigation().moveTo(targetX, targetY, targetZ, 0.78D)) {
            return false;
        }
        this.exploring = true;
        this.explorationTicksLeft = 50;
        this.setMood(MOOD_CURIOUS);
        return true;
    }

    public boolean isGrooming() {
        return this.entityData.get(DATA_GROOMING);
    }

    /** 0 clear, 1 rain, 2 thunderstorm, 3 snowfall. */
    public int getWeatherReaction() {
        return this.entityData.get(DATA_WEATHER_REACTION);
    }

    /** Starts a short grooming reaction and a brief anti-spam cooldown. */
    public boolean startGrooming(Player owner) {
        if (this.groomingCooldownTicks > 0 || this.isRemoved()) {
            return false;
        }

        this.groomingTicks = 40;
        this.groomingCooldownTicks = 60;
        this.entityData.set(DATA_GROOMING, true);
        this.setMood(MOOD_HAPPY);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(owner, 30.0F, 20.0F);
        return true;
    }

    /** Starts a small fetch game. The slime ball is a temporary world item, not consumed from the owner. */
    public boolean startFetchGame(Player owner) {
        if (this.fetchPhase != FETCH_IDLE || this.getCurrentTrick() != TRICK_NONE
                || this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.isGrooming() || this.isSeekingShelter() || this.isDayResting()
                || this.isExploring() || this.isObservingPlants()
                || this.distanceToSqr(owner) > 64.0D
                || this.tickCount < this.nextFetchGameTick
                || !(this.level() instanceof net.minecraft.server.level.ServerLevel)) {
            return false;
        }

        double angle = this.getRandom().nextDouble() * Math.PI * 2.0D;
        double ballX = this.getX() + Math.cos(angle) * 3.5D;
        double ballZ = this.getZ() + Math.sin(angle) * 3.5D;
        ItemEntity ball = new ItemEntity(this.level(), ballX, this.getY() + 0.45D,
                ballZ, new ItemStack(Items.SLIME_BALL));
        ball.setPickUpDelay(600);
        if (!this.level().addFreshEntity(ball)) {
            return false;
        }

        this.fetchBall = ball;
        this.entityData.set(DATA_PLAY_REQUEST, false);
        this.fetchPhase = FETCH_SEEK_BALL;
        this.fetchTicksRemaining = 60;
        this.nextFetchGameTick = this.tickCount + 1200;
        this.setPlayful(true);
        this.setMood(MOOD_CURIOUS);
        this.getNavigation().moveTo(ball, 1.05D);
        return true;
    }

    public boolean isPlayingFetch() {
        return this.fetchPhase != FETCH_IDLE;
    }

    /** Advances the fetch game from the server-side companion manager. */
    public boolean tickFetchGame(Player owner) {
        if (!this.isPlayingFetch()) {
            return false;
        }
        if (this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || owner.level() != this.level() || this.distanceToSqr(owner) > 256.0D
                || --this.fetchTicksRemaining <= 0) {
            this.cancelFetchGame();
            owner.sendSystemMessage(Component.translatable("message.brownie.play.cancelled"));
            return false;
        }

        if (this.fetchPhase == FETCH_SEEK_BALL) {
            if (this.fetchBall == null || this.fetchBall.isRemoved()) {
                this.cancelFetchGame();
                return false;
            }
            if (this.distanceToSqr(this.fetchBall) <= 2.25D) {
                this.fetchBall.discard();
                this.fetchBall = null;
                this.fetchPhase = FETCH_RETURN;
                this.setMood(MOOD_HAPPY);
                this.getNavigation().moveTo(owner, 1.15D);
            } else if (this.getNavigation().isDone()) {
                this.getNavigation().moveTo(this.fetchBall, 1.05D);
            }
            return true;
        }

        if (this.distanceToSqr(owner) <= 9.0D) {
            this.cancelFetchGame();
            this.gamesPlayed++;
            this.increaseBond(2);
            this.setMood(MOOD_HAPPY);
            owner.sendSystemMessage(Component.translatable("message.brownie.play.completed",
                    this.getBond()));
            return false;
        }
        if (this.getNavigation().isDone() || this.tickCount % 20 == 0) {
            this.getNavigation().moveTo(owner, 1.15D);
        }
        return true;
    }

    public void cancelFetchGame() {
        if (this.fetchBall != null && !this.fetchBall.isRemoved()) {
            this.fetchBall.discard();
        }
        this.fetchBall = null;
        this.fetchPhase = FETCH_IDLE;
        this.fetchTicksRemaining = 0;
        this.setPlayful(false);
        this.getNavigation().stop();
    }

    public int getCurrentTrick() {
        return this.entityData.get(DATA_TRICK);
    }

    public boolean isAwaitingTrickPraise() {
        return this.getCurrentTrick() == TRICK_NONE
                && this.tricksPerformed > this.tricksPraised
                && this.tickCount < this.trickPraiseUntilTick;
    }

    public int getNextTrickType() {
        int unlocked = this.getBond() >= 75 ? 4 : this.getBond() >= 50 ? 3 : this.getBond() >= 25 ? 2 : 1;
        return this.trickSequence % unlocked + 1;
    }

    public String getTrickNameKey(int trick) {
        return switch (trick) {
            case TRICK_TWIRL -> "message.brownie.trick.name.twirl";
            case TRICK_HOP -> "message.brownie.trick.name.hop";
            case TRICK_NOD -> "message.brownie.trick.name.nod";
            default -> "message.brownie.trick.name.bow";
        };
    }

    public String getNextTrickNameKey() {
        return this.getTrickNameKey(this.getNextTrickType());
    }

    /** Starts the next learned trick. Higher bond unlocks twirling and hopping. */
    public boolean performNextTrick(Player owner) {
        if (this.getCurrentTrick() != TRICK_NONE || this.fetchPhase != FETCH_IDLE
                || this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.isGrooming() || this.isSeekingShelter() || this.isDayResting()
                || this.isExploring() || this.isObservingPlants() || this.isPlayful()
                || this.distanceToSqr(owner) > 64.0D || !this.onGround()
                || this.tickCount < this.nextTrickTick) {
            return false;
        }

        int trick = this.getNextTrickType();
        int unlocked = this.getBond() >= 75 ? 4 : this.getBond() >= 50 ? 3 : this.getBond() >= 25 ? 2 : 1;
        this.trickSequence = trick % unlocked;
        this.entityData.set(DATA_TRICK, trick);
        this.entityData.set(DATA_PLAY_REQUEST, false);
        this.trickTicks = 60;
        this.nextTrickTick = this.tickCount + 80;
        this.trickPraiseUntilTick = 0;
        this.setPlayful(true);
        this.playfulTicks = 70;
        this.setMood(MOOD_HAPPY);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(owner, 30.0F, 20.0F);
        return true;
    }

    /** Keeps a trick animation active and opens a short praise window when it ends. */
    public boolean tickTrick(Player owner) {
        if (this.getCurrentTrick() == TRICK_NONE) {
            return false;
        }
        if (this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || owner.level() != this.level() || this.distanceToSqr(owner) > 100.0D) {
            this.cancelTrick();
            return false;
        }

        this.getNavigation().stop();
        this.getLookControl().setLookAt(owner, 30.0F, 20.0F);
        this.trickTicks -= 10;
        if (this.trickTicks <= 0) {
            this.entityData.set(DATA_TRICK, TRICK_NONE);
            this.tricksPerformed++;
            this.trickPraiseUntilTick = this.tickCount + 200;
            this.setPlayful(false);
            this.setMood(MOOD_HAPPY);
            owner.sendSystemMessage(Component.translatable("message.brownie.trick.finished"));
        }
        return true;
    }

    public void cancelTrick() {
        this.entityData.set(DATA_TRICK, TRICK_NONE);
        this.trickTicks = 0;
        this.setPlayful(false);
    }

    public boolean praiseTrick(Player owner) {
        if (!this.isAwaitingTrickPraise() || this.distanceToSqr(owner) > 64.0D) {
            return false;
        }
        this.tricksPraised++;
        this.trickPraiseUntilTick = 0;
        this.increaseBond(2);
        this.setMood(MOOD_HAPPY);
        owner.sendSystemMessage(Component.translatable("message.brownie.trick.praised",
                this.getBond()));
        return true;
    }

    public boolean isRequestingPlay() {
        return this.entityData.get(DATA_PLAY_REQUEST)
                && this.tickCount < this.playRequestUntilTick;
    }

    /** Brownie occasionally invites a nearby owner to play, with temperament-based odds. */
    public boolean tryRequestPlay(Player owner) {
        if (this.getBond() < 25 || this.isStaying() || this.isNightTime()
                || this.getWeatherReaction() != WEATHER_CLEAR
                || this.isGrooming() || this.isSeekingShelter() || this.isDayResting()
                || this.isExploring() || this.isObservingPlants() || this.isPlayful()
                || this.isPlayingFetch() || this.getCurrentTrick() != TRICK_NONE
                || this.distanceToSqr(owner) > 64.0D
                || this.tickCount < this.nextPlayRequestTick
                || this.tickCount < this.nextPlayRequestCheckTick
                || this.tickCount % 200 != 0) {
            return false;
        }

        this.nextPlayRequestCheckTick = this.tickCount + 600;
        int chance = switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> 45;
            case PERSONALITY_AFFECTIONATE -> 28;
            case PERSONALITY_CURIOUS -> 16;
            case PERSONALITY_CAUTIOUS -> 8;
            case PERSONALITY_SLEEPY -> 5;
            default -> 12;
        };
        if (this.getRandom().nextInt(100) >= chance) {
            return false;
        }

        this.nextPlayRequestTick = this.tickCount + 2400;
        this.playRequestUntilTick = this.tickCount + 300;
        this.entityData.set(DATA_PLAY_REQUEST, true);
        this.playfulTicks = 60;
        this.setPlayful(true);
        this.setMood(MOOD_HAPPY);
        owner.sendSystemMessage(Component.translatable("message.brownie.play.request"));
        return true;
    }

    public int getGamesPlayed() { return this.gamesPlayed; }
    public int getTricksPerformed() { return this.tricksPerformed; }
    public int getTricksPraised() { return this.tricksPraised; }

    public boolean isPlayful() {
        return this.entityData.get(DATA_PLAYFUL);
    }

    public void setPlayful(boolean playful) {
        this.entityData.set(DATA_PLAYFUL, playful);
        if (!playful) {
            this.playfulTicks = 0;
        }
    }

    /** Starts a short playful pose for a nearby owner once friendship is strong. */
    public boolean tryStartPlayfulMoment(Player owner) {
        int requiredBond = switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> 50;
            case PERSONALITY_AFFECTIONATE -> 65;
            case PERSONALITY_SLEEPY, PERSONALITY_CAUTIOUS -> 90;
            default -> 75;
        };
        int playfulChance = switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> 45;
            case PERSONALITY_AFFECTIONATE -> 30;
            case PERSONALITY_SLEEPY -> 8;
            case PERSONALITY_CAUTIOUS -> 12;
            default -> 25;
        };
        if (this.isStaying() || this.isNightTime() || this.getBond() < requiredBond
                || !this.onGround() || this.distanceToSqr(owner) > 36.0D
                || this.tickCount < this.nextPlayfulTick
                || this.tickCount % 120 != 0
                || this.getRandom().nextInt(100) >= playfulChance) {
            return false;
        }

        this.nextPlayfulTick = this.tickCount + 260;
        this.playfulTicks = 36;
        this.setPlayful(true);
        this.setMood(MOOD_HAPPY);
        this.getLookControl().setLookAt(owner, 30.0F, 20.0F);
        return true;
    }

    /**
     * Observes the surroundings once per second. After two uninterrupted minutes
     * in one kind of landscape, Brownie remembers it as a favorite habitat.
     */
    public void tickHabitatPreference(Player owner) {
        if (this.level().isClientSide() || this.isRemoved()
                || this.tickCount < this.nextHabitatSampleTick) {
            return;
        }
        this.nextHabitatSampleTick = this.tickCount + 20;
        int habitat = this.detectCurrentHabitat();
        this.currentHabitat = habitat;
        if (habitat != this.observedHabitat) {
            this.observedHabitat = habitat;
            this.habitatExposureTicks = 0;
        } else {
            this.habitatExposureTicks = Math.min(HABITAT_MEMORY_TICKS,
                    this.habitatExposureTicks + 20);
        }

        if (this.favoriteHabitat == HABITAT_UNDECIDED
                && this.habitatExposureTicks >= HABITAT_MEMORY_TICKS) {
            this.favoriteHabitat = habitat;
            owner.sendSystemMessage(Component.translatable(
                    "message.brownie.habitat.discovered",
                    Component.translatable(this.getFavoriteHabitatNameKey())));
        }

        if (this.isInFavoriteHabitat() && this.tickCount % 1200 == 0
                && !this.isNightTime() && !this.isGrooming()) {
            this.setMood(MOOD_HAPPY);
        }
    }

    private int detectCurrentHabitat() {
        BlockPos origin = this.blockPosition();
        var biome = this.level().getBiome(origin);
        int flowers = 0;
        int leaves = 0;
        int water = 0;
        int snow = 0;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    var state = this.level().getBlockState(origin.offset(dx, dy, dz));
                    if (state.is(BlockTags.FLOWERS)) flowers++;
                    if (state.is(BlockTags.LEAVES)) leaves++;
                    if (state.is(Blocks.WATER)) water++;
                    if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)
                            || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.ICE)) snow++;
                }
            }
        }

        if (this.level().precipitationAt(origin) == Biome.Precipitation.SNOW || snow >= 3) {
            return HABITAT_SNOWY;
        }
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)
                || biome.is(BiomeTags.IS_JUNGLE) || leaves >= 12) {
            return HABITAT_FOREST;
        }
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || water >= 4) {
            return HABITAT_WATERSIDE;
        }
        if (flowers >= 3) {
            return HABITAT_FLOWER_FIELDS;
        }
        return HABITAT_OPEN_FIELDS;
    }

    public int getCurrentHabitat() {
        return this.currentHabitat;
    }

    public int getFavoriteHabitat() {
        return this.favoriteHabitat;
    }

    public boolean hasFavoriteHabitat() {
        return this.favoriteHabitat != HABITAT_UNDECIDED;
    }

    public boolean isInFavoriteHabitat() {
        return this.hasFavoriteHabitat() && this.currentHabitat == this.favoriteHabitat;
    }

    public String getCurrentHabitatNameKey() {
        return habitatNameKey(this.currentHabitat);
    }

    public String getFavoriteHabitatNameKey() {
        return habitatNameKey(this.favoriteHabitat);
    }

    private static String habitatNameKey(int habitat) {
        return switch (habitat) {
            case HABITAT_FOREST -> "message.brownie.habitat.name.forest";
            case HABITAT_FLOWER_FIELDS -> "message.brownie.habitat.name.flowers";
            case HABITAT_SNOWY -> "message.brownie.habitat.name.snowy";
            case HABITAT_WATERSIDE -> "message.brownie.habitat.name.waterside";
            case HABITAT_OPEN_FIELDS -> "message.brownie.habitat.name.open";
            default -> "message.brownie.habitat.name.unknown";
        };
    }

    public int getPersonality() {
        return this.entityData.get(DATA_PERSONALITY);
    }

    public void setPersonality(int personality) {
        this.entityData.set(DATA_PERSONALITY,
                Math.max(PERSONALITY_CURIOUS, Math.min(PERSONALITY_COUNT - 1, personality)));
    }

    public void assignRandomPersonality() {
        this.setPersonality(this.getRandom().nextInt(PERSONALITY_COUNT));
    }

    public String getPersonalityNameKey() {
        return switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> "message.brownie.personality.name.playful";
            case PERSONALITY_SLEEPY -> "message.brownie.personality.name.sleepy";
            case PERSONALITY_CAUTIOUS -> "message.brownie.personality.name.cautious";
            case PERSONALITY_AFFECTIONATE -> "message.brownie.personality.name.affectionate";
            default -> "message.brownie.personality.name.curious";
        };
    }

    public String getPersonalityDescriptionKey() {
        return switch (this.getPersonality()) {
            case PERSONALITY_PLAYFUL -> "message.brownie.personality.description.playful";
            case PERSONALITY_SLEEPY -> "message.brownie.personality.description.sleepy";
            case PERSONALITY_CAUTIOUS -> "message.brownie.personality.description.cautious";
            case PERSONALITY_AFFECTIONATE -> "message.brownie.personality.description.affectionate";
            default -> "message.brownie.personality.description.curious";
        };
    }

    public double getFollowStopDistanceSquared() {
        return switch (this.getPersonality()) {
            case PERSONALITY_CAUTIOUS, PERSONALITY_AFFECTIONATE -> 6.25D;
            case PERSONALITY_PLAYFUL -> this.getBond() >= 75 ? 12.25D : 16.0D;
            default -> this.getBond() >= 75 ? 9.0D : 16.0D;
        };
    }

    public int getCoatStyle() {
        return this.entityData.get(DATA_COAT_STYLE);
    }

    public void setCoatStyle(int style) {
        this.entityData.set(DATA_COAT_STYLE, Math.max(0, Math.min(2, style)));
    }

    public int getMood() {
        return this.entityData.get(DATA_MOOD);
    }

    public void setMood(int mood) {
        this.entityData.set(DATA_MOOD, Math.max(MOOD_CALM, Math.min(MOOD_SLEEPY, mood)));
    }

    /** Cleanliness is slowly lost over time and restored by brushing. */
    public int getCleanliness() {
        return this.entityData.get(DATA_CLEANLINESS);
    }

    public void setCleanliness(int cleanliness) {
        this.entityData.set(DATA_CLEANLINESS, Math.max(0, Math.min(100, cleanliness)));
    }

    public int getBond() {
        return this.entityData.get(DATA_BOND);
    }

    /** Favorite treat: 0 wheat, 1 carrot, 2 sugar, 3 apple, 4 golden carrot. */
    public int getFavoriteTreat() {
        return this.entityData.get(DATA_FAVORITE_TREAT);
    }

    public void setFavoriteTreat(int favoriteTreat) {
        this.entityData.set(DATA_FAVORITE_TREAT,
                Math.max(0, Math.min(FAVORITE_TREAT_COUNT - 1, favoriteTreat)));
    }

    public boolean isFavoriteTreat(ItemStack stack) {
        return switch (this.getFavoriteTreat()) {
            case 0 -> stack.is(Items.WHEAT);
            case 1 -> stack.is(Items.CARROT);
            case 2 -> stack.is(Items.SUGAR);
            case 4 -> stack.is(Items.GOLDEN_CARROT);
            default -> stack.is(Items.APPLE);
        };
    }

    public void setBond(int bond) {
        this.entityData.set(DATA_BOND, Math.max(0, Math.min(MAX_BOND, bond)));
    }

    /** Adds bond points and returns the actual amount gained after applying the cap. */
    public int increaseBond(int amount) {
        int before = this.getBond();
        this.setBond(before + Math.max(0, amount));
        return this.getBond() - before;
    }

    /** Four relationship stages: acquaintance, pal, friend and best friend. */
    public int getBondStage() {
        return Math.min(3, this.getBond() / 25);
    }

    public SimpleContainer getStorage() {
        return this.storage;
    }

    public void openStorage(ServerPlayer player) {
        if (!this.isOwnedBy(player) || this.isRemoved() || this.distanceToSqr(player) >= 64.0D) {
            player.sendSystemMessage(Component.translatable("message.brownie.bag_too_far"));
            return;
        }

        player.openMenu(new SimpleMenuProvider(
                (containerId, playerInventory, menuPlayer) ->
                        new BrownieControlMenu(containerId, playerInventory, menuPlayer, this),
                Component.translatable("container.brownie.storage")
        ));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        if (this.ownerUuid != null) {
            output.putString("BrownieOwner", this.ownerUuid.toString());
        }
        output.putBoolean("BrownieStaying", this.staying);
        output.putInt("BrownieCoatStyle", this.getCoatStyle());
        output.putInt("BrownieMood", this.getMood());
        output.putInt("BrownieBond", this.getBond());
        output.putInt("BrownieFavoriteTreat", this.getFavoriteTreat());
        output.putInt("BrowniePersonality", this.getPersonality());
        output.putInt("BrownieFavoriteHabitat", this.favoriteHabitat);
        output.putInt("BrownieGamesPlayed", this.gamesPlayed);
        output.putInt("BrownieTricksPerformed", this.tricksPerformed);
        output.putInt("BrownieTricksPraised", this.tricksPraised);
        output.putInt("BrownieTrickSequence", this.trickSequence);
        output.putInt("BrownieCleanliness", this.getCleanliness());
        if (this.hasFavoriteRestSpot()) {
            output.putBoolean("BrownieHasFavoriteRestSpot", true);
            output.putInt("BrownieFavoriteRestX", this.favoriteRestSpot.getX());
            output.putInt("BrownieFavoriteRestY", this.favoriteRestSpot.getY());
            output.putInt("BrownieFavoriteRestZ", this.favoriteRestSpot.getZ());
            output.putString("BrownieFavoriteRestDimension", this.favoriteRestDimension);
            output.putInt("BrownieFavoriteRestVisits", this.favoriteRestSpotVisits);
        }
        ContainerHelper.saveAllItems(output.child("BrownieStorage"), this.storage.getItems(), true);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);

        String savedOwner = input.getStringOr("BrownieOwner", "");
        this.ownerUuid = null;
        if (!savedOwner.isBlank()) {
            try {
                this.ownerUuid = UUID.fromString(savedOwner);
            } catch (IllegalArgumentException ignored) {
                // Ignore invalid legacy data and let the owner tag provide compatibility.
            }
        }

        this.setStaying(input.getBooleanOr("BrownieStaying", this.entityTags().contains(LEGACY_STAY_TAG)));
        this.setCoatStyle(input.getIntOr("BrownieCoatStyle", 0));
        this.setMood(input.getIntOr("BrownieMood", MOOD_CALM));
        this.setBond(input.getIntOr("BrownieBond", 0));
        // Old worlds without this field keep a predictable apple preference.
        this.setFavoriteTreat(input.getIntOr("BrownieFavoriteTreat", 3));
        this.setPersonality(input.getIntOr("BrowniePersonality", PERSONALITY_CURIOUS));
        int savedHabitat = input.getIntOr("BrownieFavoriteHabitat", HABITAT_UNDECIDED);
        this.favoriteHabitat = savedHabitat >= 0 && savedHabitat < HABITAT_COUNT
                ? savedHabitat : HABITAT_UNDECIDED;
        this.gamesPlayed = Math.max(0, input.getIntOr("BrownieGamesPlayed", 0));
        this.tricksPerformed = Math.max(0, input.getIntOr("BrownieTricksPerformed", 0));
        this.tricksPraised = Math.max(0, Math.min(this.tricksPerformed,
                input.getIntOr("BrownieTricksPraised", 0)));
        this.trickSequence = Math.max(0, input.getIntOr("BrownieTrickSequence", 0));
        this.entityData.set(DATA_TRICK, TRICK_NONE);
        this.entityData.set(DATA_PLAY_REQUEST, false);
        this.trickTicks = 0;
        this.trickPraiseUntilTick = 0;
        this.observedHabitat = HABITAT_UNDECIDED;
        this.habitatExposureTicks = 0;
        this.currentHabitat = HABITAT_OPEN_FIELDS;
        this.nextHabitatSampleTick = 0;
        this.setCleanliness(input.getIntOr("BrownieCleanliness", 100));
        this.favoriteRestSpot = null;
        this.favoriteRestDimension = "";
        this.favoriteRestSpotVisits = 0;
        if (input.getBooleanOr("BrownieHasFavoriteRestSpot", false)) {
            String savedDimension = input.getStringOr("BrownieFavoriteRestDimension", "");
            if (savedDimension.equals(this.level().dimension().toString())) {
                this.favoriteRestSpot = new BlockPos(
                        input.getIntOr("BrownieFavoriteRestX", 0),
                        input.getIntOr("BrownieFavoriteRestY", 0),
                        input.getIntOr("BrownieFavoriteRestZ", 0));
                this.favoriteRestDimension = savedDimension;
                this.favoriteRestSpotVisits = Math.max(1,
                        Math.min(5, input.getIntOr("BrownieFavoriteRestVisits", 1)));
            }
        }
        this.storage.clearContent();
        ContainerHelper.loadAllItems(input.childOrEmpty("BrownieStorage"), this.storage.getItems());
    }
}
