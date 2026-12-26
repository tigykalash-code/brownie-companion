package com.brownie.companion.menu;

import com.brownie.companion.entity.BrownieEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Brownie's four-row chest menu:
 * row 1 = actions, row 2 = bond meter, row 3 = live status, row 4 = personal bag.
 * Decorative controls are server-side click targets and cannot be moved as items.
 */
public final class BrownieControlMenu extends ChestMenu {
    private static final int CONTROL_END = 27;
    private static final int BAG_START = 27;
    private static final int BAG_SIZE = 9;
    private static final int PANEL_SIZE = 36;

    private final BrownieEntity brownie;
    private final SimpleContainer panel;

    public BrownieControlMenu(int id, Inventory playerInventory, Player player, BrownieEntity brownie) {
        this(id, playerInventory, player, brownie, createPanel(brownie));
    }

    private BrownieControlMenu(int id, Inventory playerInventory, Player player,
                               BrownieEntity brownie, SimpleContainer panel) {
        super(MenuType.GENERIC_9x4, id, playerInventory, panel, 4);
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
        // Action row.
        panel.setItem(0, named(brownie.isStaying() ? Items.OAK_DOOR : Items.LEAD,
                brownie.isStaying() ? "menu.brownie.follow" : "menu.brownie.stay"));
        panel.setItem(1, named(Items.BOOK, "menu.brownie.bond"));
        panel.setItem(2, named(Items.CLOCK, "menu.brownie.mood"));
        panel.setItem(3, named(Items.LEATHER_HORSE_ARMOR, "menu.brownie.coat"));
        panel.setItem(4, named(Items.COMPASS, "menu.brownie.call"));
        panel.setItem(5, named(Items.GOLDEN_CARROT, "menu.brownie.feed"));
        panel.setItem(6, named(Items.NAME_TAG, "menu.brownie.personality"));
        panel.setItem(7, named(Items.CHEST, "menu.brownie.bag"));
        panel.setItem(8, named(Items.BARRIER, "menu.brownie.close_hint"));

        // Nine-segment bond meter. ColorCollection replaces the old per-color item constants in 26.3.
        int bond = brownie.getBond();
        for (int i = 0; i < 9; i++) {
            Item segment = (i * 100 / 9) < bond
                    ? Items.STAINED_GLASS_PANE.lime()
                    : Items.STAINED_GLASS_PANE.gray();
            panel.setItem(9 + i, named(segment,
                    Component.translatable("menu.brownie.bond_segment", bond)));
        }

        // Live status row.
        panel.setItem(18, named(moodItem(),
                Component.translatable("menu.brownie.mood_value", Component.translatable(moodKey()))));
        panel.setItem(19, named(stageItem(),
                Component.translatable("menu.brownie.stage_value",
                        Component.translatable("message.brownie.bond.stage." + brownie.getBondStage()))));
        panel.setItem(20, named(coatItem(),
                Component.translatable("menu.brownie.coat_value", Component.translatable(coatKey()))));
        panel.setItem(21, named(brownie.isStaying() ? Items.BED.red() : Items.BED.green(),
                brownie.isStaying() ? "menu.brownie.state_home" : "menu.brownie.state_follow"));
        panel.setItem(22, named(Items.NAME_TAG, "menu.brownie.personality_value"));
        panel.setItem(23, named(Items.GOLDEN_CARROT,
                Component.translatable("menu.brownie.bond.current", bond,
                        Component.translatable("message.brownie.bond.stage." + brownie.getBondStage()))));
        panel.setItem(24, named(Items.CHEST, "menu.brownie.bag_value"));
        panel.setItem(25, named(
                brownie.isPlayful() ? Items.SLIME_BALL
                        : brownie.isObservingPlants() ? Items.POPPY
                        : brownie.isExploring() ? Items.COMPASS
                        : brownie.isNightTime() ? Items.BED.white() : Items.POPPY,
                brownie.isPlayful() ? "menu.brownie.habit.playful"
                        : brownie.isObservingPlants() ? "menu.brownie.habit.plants"
                        : brownie.isExploring() ? "menu.brownie.habit.exploring"
                        : brownie.isNightTime() ? "menu.brownie.habit.resting" : "menu.brownie.habit.nearby"));
        panel.setItem(26, named(Items.STAINED_GLASS_PANE.lightGray(), "menu.brownie.panel_hint"));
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

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        // Slots 0-26 are controls/status. Never let a click, drag or hotbar swap move them.
        if (slotId >= 0 && slotId < CONTROL_END) {
            if (slotId >= 9 || input != ContainerInput.PICKUP) {
                return;
            }
            if (!brownie.isOwnedBy(player) || brownie.isRemoved()) {
                return;
            }

            switch (slotId) {
                case 0 -> {
                    brownie.setStaying(!brownie.isStaying());
                    if (brownie.isStaying()) {
                        brownie.getNavigation().stop();
                    } else {
                        brownie.getNavigation().moveTo(player, 1.1D);
                    }
                    brownie.setMood(BrownieEntity.MOOD_HAPPY);
                    player.sendSystemMessage(Component.translatable(brownie.isStaying()
                            ? "message.brownie.mode.stay" : "message.brownie.mode.follow"));
                }
                case 1 -> player.sendSystemMessage(Component.translatable(
                        "message.brownie.bond.current", brownie.getBond(),
                        Component.translatable("message.brownie.bond.stage." + brownie.getBondStage())));
                case 2 -> player.sendSystemMessage(Component.translatable(moodKey()));
                case 3 -> {
                    brownie.setCoatStyle((brownie.getCoatStyle() + 1) % 3);
                    player.sendSystemMessage(Component.translatable(coatKey()));
                }
                case 4 -> {
                    brownie.setStaying(false);
                    brownie.getNavigation().moveTo(player, 1.25D);
                    brownie.setMood(BrownieEntity.MOOD_HAPPY);
                    player.sendSystemMessage(Component.translatable("message.brownie.call"));
                }
                case 5 -> feedFromHand(player);
                case 6 -> player.sendSystemMessage(Component.translatable("message.brownie.personality"));
                default -> {
                    // The bag is already visible in the bottom row; other controls are informational.
                }
            }

            refreshPanel();
            broadcastChanges();
            return;
        }

        if (slotId >= BAG_START && slotId < BAG_START + BAG_SIZE) {
            super.clicked(slotId, button, input, player);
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
        int gained = brownie.increaseBond(value);
        if (gained > 0 && !player.getAbilities().instabuild) {
            held.shrink(1);
        }
        brownie.setMood(BrownieEntity.MOOD_HAPPY);
        player.sendSystemMessage(Component.translatable("message.brownie.feed",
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
        // Shift-click is disabled for now so decorative control items can never enter the bag.
        return ItemStack.EMPTY;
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
