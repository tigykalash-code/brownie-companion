package com.brownie.companion.entity;

import com.brownie.companion.BrownieCompanion;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * Registration for Brownie's own persistent entity type.
 */
public final class BrownieEntities {
    public static final ResourceKey<EntityType<?>> BROWNIE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(BrownieCompanion.MOD_ID, "brownie"));

    public static final EntityType<BrownieEntity> BROWNIE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            BROWNIE_KEY,
            EntityType.Builder.of(BrownieEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.3F)
                    .clientTrackingRange(10)
                    .build(BROWNIE_KEY)
    );

    private BrownieEntities() {
    }

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(BROWNIE, AbstractHorse.createBaseHorseAttributes());
    }
}
