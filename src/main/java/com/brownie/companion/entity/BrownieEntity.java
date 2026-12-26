package com.brownie.companion.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.Level;

/**
 * Brownie's dedicated entity type.
 *
 * It temporarily inherits vanilla horse behaviour and visuals while the
 * custom pony model, renderer and companion-specific inventory are built.
 */
public final class BrownieEntity extends Horse {
    public BrownieEntity(EntityType<? extends Horse> type, Level level) {
        super(type, level);
    }
}
