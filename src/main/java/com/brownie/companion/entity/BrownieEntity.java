package com.brownie.companion.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

/**
 * Brownie's dedicated entity.
 *
 * The companion bag and owner/follow state are written into the entity's save
 * data, so they survive chunk unloads and world restarts.
 */
public final class BrownieEntity extends Horse {
    private static final int STORAGE_SIZE = 9;
    private static final String LEGACY_STAY_TAG = "brownie_mode_stay";

    private UUID ownerUuid;
    private boolean staying;
    private final SimpleContainer storage;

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

    public void setOwner(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public boolean isOwnedBy(Player player) {
        if (this.ownerUuid != null) {
            return this.ownerUuid.equals(player.getUUID());
        }
        // Compatibility for Brownie entities created by earlier prototype builds.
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
            this.addTag(LEGACY_STAY_TAG);
        } else {
            this.removeTag(LEGACY_STAY_TAG);
        }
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
                        new ChestMenu(MenuType.GENERIC_9x1, containerId, playerInventory, this.storage, 1),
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

        this.staying = input.getBooleanOr("BrownieStaying", this.entityTags().contains(LEGACY_STAY_TAG));
        this.setNoAi(this.staying);
        this.storage.clearContent();
        ContainerHelper.loadAllItems(input.childOrEmpty("BrownieStorage"), this.storage.getItems());
    }
}
