package com.brownie.companion.menu;

import com.brownie.companion.entity.BrownieEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Server-side control panel presented as a 3-row chest:
 * top row = actions, middle row = live status, bottom row = Brownie's 9-slot bag.
 * The client uses vanilla GENERIC_9x3 rendering; clicks on the first 18 slots are
 * intercepted here and never move the decorative control items.
 */
public final class BrownieControlMenu extends ChestMenu {
    private static final int CONTROL_SLOTS = 18;
    private static final int BAG_START = 18;
    private final BrownieEntity brownie;
    private final SimpleContainer panel;

    public BrownieControlMenu(int id, Inventory playerInventory, Player player, BrownieEntity brownie) {
        this(id, playerInventory, player, brownie, createPanel(brownie));
    }

    private BrownieControlMenu(int id, Inventory playerInventory, Player player,
                               BrownieEntity brownie, SimpleContainer panel) {
        super(MenuType.GENERIC_9x3, id, playerInventory, panel, 3);
        this.brownie = brownie;
        this.panel = panel;
        refreshPanel();
    }

    private static SimpleContainer createPanel(BrownieEntity brownie) {
        SimpleContainer panel = new SimpleContainer(27);
        for (int i = 0; i < 9; i++) {
            panel.setItem(BAG_START + i, brownie.getStorage().getItem(i).copy());
        }
        return panel;
    }

    private static ItemStack named(net.minecraft.world.item.Item item, String translationKey) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(translationKey));
        return stack;
    }

    private void refreshPanel() {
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

        int bond = brownie.getBond();
        for (int i = 0; i < 9; i++) {
            ItemStack bar = named(i * 100 / 9 < bond ? Items.LIME_STAINED_GLASS_PANE
                    : Items.GRAY_STAINED_GLASS_PANE, "menu.brownie.bond_segment");
            panel.setItem(9 + i, bar);
        }
        panel.setItem(13, named(moodItem(), "menu.brownie.mood_value"));
        panel.setItem(14, named(stageItem(), "menu.brownie.stage_value"));
        panel.setItem(15, named(coatItem(), "menu.brownie.coat_value"));
        panel.setItem(16, named(brownie.isStaying() ? Items.RED_BED : Items.GREEN_BED,
                brownie.isStaying() ? "menu.brownie.state_home" : "menu.brownie.state_follow"));
    }

    private net.minecraft.world.item.Item moodItem() {
        return switch (brownie.getMood()) {
            case BrownieEntity.MOOD_CURIOUS -> Items.SPYGLASS;
            case BrownieEntity.MOOD_HAPPY -> Items.CAKE;
            case BrownieEntity.MOOD_SLEEPY -> Items.WHITE_BED;
            default -> Items.POPPY;
        };
    }

    private net.minecraft.world.item.Item stageItem() {
        return switch (brownie.getBondStage()) {
            case 1 -> Items.COPPER_INGOT;
            case 2 -> Items.GOLD_INGOT;
            case 3 -> Items.DIAMOND;
            default -> Items.IRON_NUGGET;
        };
    }

    private net.minecraft.world.item.Item coatItem() {
        return switch (brownie.getCoatStyle()) {
            case 1 -> Items.SNOWBALL;
            case 2 -> Items.ORANGE_DYE;
            default -> Items.BROWN_DYE;
        };
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < CONTROL_SLOTS) {
            if (clickType != ClickType.PICKUP && clickType != ClickType.QUICK_MOVE) return;
            if (!brownie.isOwnedBy(player) || brownie.isRemoved()) return;
            switch (slotId) {
                case 0 -> {
                    brownie.setStaying(!brownie.isStaying());
                    if (brownie.isStaying()) brownie.getNavigation().stop();
                    else brownie.getNavigation().moveTo(player, 1.1D);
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
                default -> { }
            }
            refreshPanel();
            broadcastChanges();
            return;
        }
        if (slotId >= BAG_START && slotId < BAG_START + 9) {
            super.clicked(slotId, button, clickType, player);
            return;
        }
        // Prevent shift-clicks from putting player items into the decorative panel.
        if (clickType == ClickType.QUICK_MOVE) return;
        super.clicked(slotId, button, clickType, player);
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
        if (gained > 0 && !player.getAbilities().instabuild) held.shrink(1);
        brownie.setMood(BrownieEntity.MOOD_HAPPY);
        player.sendSystemMessage(Component.translatable("message.brownie.feed",
                brownie.getBond(), Component.translatable("message.brownie.bond.stage." + brownie.getBondStage())));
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
        // The control panel is intentionally click-operated; avoid shifting its icons.
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        for (int i = 0; i < 9; i++) {
            brownie.getStorage().setItem(i, panel.getItem(BAG_START + i).copy());
        }
    }
}
