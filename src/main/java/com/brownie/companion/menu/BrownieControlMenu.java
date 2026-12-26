package com.brownie.companion.menu;

import com.brownie.companion.entity.BrownieEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Six-row Brownie screen.
 * Rows 1-3 are the fixed control dashboard; rows 4-6 are a normal 27-slot
 * container with standard click, drag, hotbar and shift-click item movement.
 */
public final class BrownieControlMenu extends ChestMenu {
    private static final int CONTROL_END = 27;
    private static final int BAG_START = CONTROL_END;
    private static final int BAG_SIZE = 27;
    private static final int PANEL_SIZE = 54;

    private final BrownieEntity brownie;
    private final SimpleContainer panel;

    public BrownieControlMenu(int id, Inventory playerInventory, Player player, BrownieEntity brownie) {
        this(id, playerInventory, player, brownie, createPanel(brownie));
    }

    private BrownieControlMenu(int id, Inventory playerInventory, Player player,
                               BrownieEntity brownie, SimpleContainer panel) {
        super(MenuType.GENERIC_9x6, id, playerInventory, panel, 6);
        this.brownie = brownie;
        this.panel = panel;
        refreshPanel();
    }

    private static SimpleContainer createPanel(BrownieEntity brownie) {
        SimpleContainer panel = new SimpleContainer(PANEL_SIZE);
        for (int i = 0; i < BAG_SIZE; i++) {
            panel.setItem(BAG_START + i, brownie.getStorage().getItem(i).copy());
        }
        return panel;
    }

    private static ItemStack named(Item item, String translationKey) {
        return named(item, Component.translatable(translationKey));
    }

    private static ItemStack named(Item item, Component name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, name);
        return stack;
    }

    @Override
    public void broadcastChanges() {
        if (!brownie.isRemoved()) {
            refreshPanel();
        }
        super.broadcastChanges();
    }

    private void refreshPanel() {
        // Row 1 — actions.
        panel.setItem(0, named(brownie.isStaying() ? Items.OAK_DOOR : Items.LEAD,
                brownie.isStaying() ? "menu.brownie.follow" : "menu.brownie.stay"));
        panel.setItem(1, named(Items.COMPASS, "menu.brownie.call"));
        panel.setItem(2, named(Items.GOLDEN_CARROT, "menu.brownie.feed"));
        panel.setItem(3, named(Items.LEATHER_HORSE_ARMOR, "menu.brownie.coat"));
        panel.setItem(4, named(moodItem(), Component.translatable(
                "menu.brownie.mood_value", Component.translatable(moodKey()))));
        panel.setItem(5, named(stageItem(), Component.translatable(
                "menu.brownie.stage_value",
                Component.translatable("message.brownie.bond.stage." + brownie.getBondStage()))));
        panel.setItem(6, named(personalityItem(), Component.translatable(
                "menu.brownie.personality_value", Component.translatable(brownie.getPersonalityNameKey()))));
        panel.setItem(7, named(Items.SLIME_BALL, "menu.brownie.play.fetch"));
        panel.setItem(8, named(brownie.isAwaitingTrickPraise() ? Items.CAKE : Items.NOTE_BLOCK,
                trickActionLabel()));

        // Row 2 — bond meter.
        int bond = brownie.getBond();
        for (int i = 0; i < 9; i++) {
            Item segment = (i * 100 / 9) < bond
                    ? Items.STAINED_GLASS_PANE.lime()
                    : Items.STAINED_GLASS_PANE.gray();
            panel.setItem(9 + i, named(segment,
                    Component.translatable("menu.brownie.bond_segment", bond)));
        }

        // Row 3 — status summary.
        panel.setItem(18, named(moodItem(),
                Component.translatable("menu.brownie.mood_value", Component.translatable(moodKey()))));
        panel.setItem(19, named(stageItem(),
                Component.translatable("menu.brownie.stage_value",
                        Component.translatable("message.brownie.bond.stage." + brownie.getBondStage()))));
        panel.setItem(20, named(coatItem(),
                Component.translatable("menu.brownie.coat_value", Component.translatable(coatKey()))));
        panel.setItem(21, named(brownie.isStaying() ? Items.BED.red() : Items.BED.green(),
                brownie.isStaying() ? "menu.brownie.state_home" : "menu.brownie.state_follow"));
        panel.setItem(22, named(habitatItem(), habitatLabel()));
        panel.setItem(23, named(favoriteTreatItem(), favoriteTreatKey()));
        panel.setItem(24, named(Items.BOOK, Component.translatable(
                "menu.brownie.history_value", brownie.getGamesPlayed(),
                brownie.getTricksPerformed(), brownie.getTricksPraised())));
        panel.setItem(25, named(habitItem(), habitLabel()));
        panel.setItem(26, named(Items.BRUSH,
                Component.translatable("menu.brownie.cleanliness_value", brownie.getCleanliness())));
    }

    private Component trickActionLabel() {
        return brownie.isAwaitingTrickPraise()
                ? Component.translatable("menu.brownie.trick.praise")
                : Component.translatable("menu.brownie.trick.perform",
                        Component.translatable(brownie.getNextTrickNameKey()));
    }

    private Item habitatItem() {
        return switch (brownie.hasFavoriteHabitat()
                ? brownie.getFavoriteHabitat() : brownie.getCurrentHabitat()) {
            case BrownieEntity.HABITAT_FOREST -> Items.OAK_LEAVES;
            case BrownieEntity.HABITAT_FLOWER_FIELDS -> Items.POPPY;
            case BrownieEntity.HABITAT_SNOWY -> Items.SNOWBALL;
            case BrownieEntity.HABITAT_WATERSIDE -> Items.WATER_BUCKET;
            default -> Items.GRASS_BLOCK;
        };
    }

    private Component habitatLabel() {
        return brownie.hasFavoriteHabitat()
                ? Component.translatable("menu.brownie.habitat.favorite",
                        Component.translatable(brownie.getFavoriteHabitatNameKey()))
                : Component.translatable("menu.brownie.habitat.learning",
                        Component.translatable(brownie.getCurrentHabitatNameKey()));
    }

    private Item personalityItem() {
        return switch (brownie.getPersonality()) {
            case BrownieEntity.PERSONALITY_PLAYFUL -> Items.SLIME_BALL;
            case BrownieEntity.PERSONALITY_SLEEPY -> Items.BED.white();
            case BrownieEntity.PERSONALITY_CAUTIOUS -> Items.SHIELD;
            case BrownieEntity.PERSONALITY_AFFECTIONATE -> Items.CAKE;
            default -> Items.SPYGLASS;
        };
    }

    private Item moodItem() {
        return switch (brownie.getMood()) {
            case BrownieEntity.MOOD_CURIOUS -> Items.SPYGLASS;
            case BrownieEntity.MOOD_HAPPY -> Items.CAKE;
            case BrownieEntity.MOOD_SLEEPY -> Items.BED.white();
            default -> Items.POPPY;
        };
    }

    private Item stageItem() {
        return switch (brownie.getBondStage()) {
            case 1 -> Items.COPPER_INGOT;
            case 2 -> Items.GOLD_INGOT;
            case 3 -> Items.DIAMOND;
            default -> Items.IRON_NUGGET;
        };
    }

    private Item coatItem() {
        return switch (brownie.getCoatStyle()) {
            case 1 -> Items.SNOWBALL;
            case 2 -> Items.DYE.orange();
            default -> Items.DYE.brown();
        };
    }

    private Item favoriteTreatItem() {
        return switch (brownie.getFavoriteTreat()) {
            case 0 -> Items.WHEAT;
            case 1 -> Items.CARROT;
            case 2 -> Items.SUGAR;
            case 4 -> Items.GOLDEN_CARROT;
            default -> Items.APPLE;
        };
    }

    private String favoriteTreatKey() {
        return switch (brownie.getFavoriteTreat()) {
            case 0 -> "menu.brownie.favorite.wheat";
            case 1 -> "menu.brownie.favorite.carrot";
            case 2 -> "menu.brownie.favorite.sugar";
            case 4 -> "menu.brownie.favorite.golden_carrot";
            default -> "menu.brownie.favorite.apple";
        };
    }

    private Item habitItem() {
        if (brownie.isPlayingFetch()) return Items.SLIME_BALL;
        if (brownie.getCurrentTrick() != BrownieEntity.TRICK_NONE) return Items.NOTE_BLOCK;
        if (brownie.isRequestingPlay()) return Items.SLIME_BALL;
        if (brownie.isDayResting()) return Items.BED.red();
        if (brownie.isSeekingShelter()) return Items.OAK_LEAVES;
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_THUNDER) return Items.BELL;
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_SNOW) return Items.SNOWBALL;
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_RAIN) return Items.WATER_BUCKET;
        if (brownie.isGrooming()) return Items.BRUSH;
        if (brownie.isPlayful()) return Items.SLIME_BALL;
        if (brownie.isObservingPlants()) return Items.POPPY;
        if (brownie.isExploring()) return Items.COMPASS;
        if (brownie.isNightTime()) return Items.BED.white();
        if (brownie.hasFavoriteRestSpot()) return Items.COMPASS;
        return Items.CLOCK;
    }

    private Component habitLabel() {
        boolean hasActiveHabit = brownie.isDayResting() || brownie.isSeekingShelter()
                || brownie.getWeatherReaction() != BrownieEntity.WEATHER_CLEAR
                || brownie.isGrooming() || brownie.isPlayful()
                || brownie.isObservingPlants() || brownie.isExploring() || brownie.isNightTime();
        if (!hasActiveHabit && brownie.hasFavoriteRestSpot()) {
            BlockPos spot = brownie.getFavoriteRestSpot();
            return Component.translatable("menu.brownie.habit.favorite_spot",
                    spot.getX(), spot.getY(), spot.getZ(), brownie.getFavoriteRestSpotVisits());
        }
        return Component.translatable(habitKey());
    }

    private String habitKey() {
        if (brownie.isPlayingFetch()) return "menu.brownie.habit.fetch";
        if (brownie.getCurrentTrick() != BrownieEntity.TRICK_NONE) return "menu.brownie.habit.trick";
        if (brownie.isRequestingPlay()) return "menu.brownie.habit.request";
        if (brownie.isDayResting()) return "menu.brownie.habit.day_rest";
        if (brownie.isSeekingShelter()) return "menu.brownie.habit.shelter";
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_THUNDER) return "menu.brownie.habit.thunder";
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_SNOW) return "menu.brownie.habit.snow";
        if (brownie.getWeatherReaction() == BrownieEntity.WEATHER_RAIN) return "menu.brownie.habit.rain";
        if (brownie.isGrooming()) return "menu.brownie.habit.grooming";
        if (brownie.isPlayful()) return "menu.brownie.habit.playful";
        if (brownie.isObservingPlants()) return "menu.brownie.habit.plants";
        if (brownie.isExploring()) return "menu.brownie.habit.exploring";
        if (brownie.isNightTime()) return "menu.brownie.habit.resting";
        return "menu.brownie.habit.nearby";
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId >= 0 && slotId < CONTROL_END) {
            if (input != ContainerInput.PICKUP || !brownie.isOwnedBy(player) || brownie.isRemoved()) {
                return;
            }

            switch (slotId) {
                case 0 -> {
                    brownie.setStaying(!brownie.isStaying());
                    if (brownie.isStaying()) brownie.getNavigation().stop();
                    else brownie.getNavigation().moveTo(player, 1.1D);
                    brownie.setMood(BrownieEntity.MOOD_HAPPY);
                    player.sendSystemMessage(Component.translatable(brownie.isStaying()
                            ? "message.brownie.mode.stay" : "message.brownie.mode.follow"));
                }
                case 1 -> {
                    brownie.setStaying(false);
                    brownie.getNavigation().moveTo(player, 1.25D);
                    brownie.setMood(BrownieEntity.MOOD_HAPPY);
                    player.sendSystemMessage(Component.translatable("message.brownie.call"));
                }
                case 2 -> feedFromHand(player);
                case 3 -> {
                    brownie.setCoatStyle((brownie.getCoatStyle() + 1) % 3);
                    player.sendSystemMessage(Component.translatable(coatKey()));
                }
                case 4 -> player.sendSystemMessage(Component.translatable(moodKey()));
                case 5 -> player.sendSystemMessage(Component.translatable(
                        "message.brownie.bond.current", brownie.getBond(),
                        Component.translatable("message.brownie.bond.stage." + brownie.getBondStage())));
                case 6 -> player.sendSystemMessage(Component.translatable(brownie.getPersonalityDescriptionKey()));
                case 7 -> {
                    if (brownie.startFetchGame(player)) {
                        player.sendSystemMessage(Component.translatable("message.brownie.play.started"));
                    } else {
                        player.sendSystemMessage(Component.translatable("message.brownie.play.unavailable"));
                    }
                }
                case 22 -> player.sendSystemMessage(brownie.hasFavoriteHabitat()
                        ? Component.translatable("message.brownie.habitat.favorite",
                                Component.translatable(brownie.getFavoriteHabitatNameKey()))
                        : Component.translatable("message.brownie.habitat.learning",
                                Component.translatable(brownie.getCurrentHabitatNameKey())));
                case 8 -> {
                    if (brownie.isAwaitingTrickPraise()) {
                        if (!brownie.praiseTrick(player)) {
                            player.sendSystemMessage(Component.translatable("message.brownie.trick.praise_expired"));
                        }
                    } else if (brownie.performNextTrick(player)) {
                        player.sendSystemMessage(Component.translatable("message.brownie.trick.started",
                                Component.translatable(brownie.getTrickNameKey(brownie.getCurrentTrick()))));
                    } else {
                        player.sendSystemMessage(Component.translatable("message.brownie.trick.unavailable"));
                    }
                }
                case 24 -> player.sendSystemMessage(Component.translatable("message.brownie.history",
                        brownie.getGamesPlayed(), brownie.getTricksPerformed(), brownie.getTricksPraised()));
                case 25 -> {
                    BlockPos spot = brownie.getFavoriteRestSpot();
                    player.sendSystemMessage(spot == null
                            ? Component.translatable("message.brownie.favorite_spot.not_found")
                            : Component.translatable("message.brownie.favorite_spot.current",
                                    spot.getX(), spot.getY(), spot.getZ(), brownie.getFavoriteRestSpotVisits()));
                }
                default -> {
                    // The bond meter and status row are display-only.
                }
            }
            refreshPanel();
            broadcastChanges();
            return;
        }
        super.clicked(slotId, button, input, player);
    }

    private void feedFromHand(Player player) {
        ItemStack held = player.getMainHandItem();
        int value = held.is(Items.GOLDEN_CARROT) ? 8
                : held.is(Items.APPLE) ? 5
                : held.is(Items.SUGAR) ? 4
                : held.is(Items.CARROT) ? 3
                : held.is(Items.WHEAT) ? 2 : 0;
        if (value == 0) {
            player.sendSystemMessage(Component.translatable("message.brownie.feed_hint"));
            return;
        }
        if (brownie.getBond() >= BrownieEntity.MAX_BOND) {
            player.sendSystemMessage(Component.translatable("message.brownie.bond.max"));
            return;
        }

        boolean favorite = brownie.isFavoriteTreat(held);
        int gain = favorite ? value + Math.max(2, value / 2) : value;
        brownie.increaseBond(gain);
        if (!player.getAbilities().instabuild) held.shrink(1);
        brownie.setMood(BrownieEntity.MOOD_HAPPY);
        player.sendSystemMessage(Component.translatable(
                favorite ? "message.brownie.feed.favorite" : "message.brownie.feed",
                brownie.getBond(),
                Component.translatable("message.brownie.bond.stage." + brownie.getBondStage())));
    }

    private String moodKey() {
        return switch (brownie.getMood()) {
            case BrownieEntity.MOOD_CURIOUS -> "message.brownie.mood.curious";
            case BrownieEntity.MOOD_HAPPY -> "message.brownie.mood.happy";
            case BrownieEntity.MOOD_SLEEPY -> "message.brownie.mood.sleepy";
            default -> "message.brownie.mood.calm";
        };
    }

    private String coatKey() {
        return switch (brownie.getCoatStyle()) {
            case 1 -> "message.brownie.coat.winter";
            case 2 -> "message.brownie.coat.autumn";
            default -> "message.brownie.coat.default";
        };
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) return ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack source = slot.getItem();
        ItemStack original = source.copy();

        if (index < BAG_START) {
            return ItemStack.EMPTY;
        } else if (index < BAG_START + BAG_SIZE) {
            if (!this.moveItemStackTo(source, BAG_START + BAG_SIZE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(source, BAG_START, BAG_START + BAG_SIZE, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        if (source.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, source);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return !brownie.isRemoved()
                && brownie.isOwnedBy(player)
                && brownie.distanceToSqr(player) < 64.0D;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        for (int i = 0; i < BAG_SIZE; i++) {
            brownie.getStorage().setItem(i, panel.getItem(BAG_START + i).copy());
        }
    }
}
