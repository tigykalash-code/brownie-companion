package com.brownie.companion;

import com.brownie.companion.entity.BrownieEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.HorseRenderer;

/**
 * Client-side renderer registration.
 * The dedicated pony model will replace the temporary horse renderer later.
 */
public final class BrownieCompanionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(BrownieEntities.BROWNIE, HorseRenderer::new);
    }
}
