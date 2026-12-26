package com.brownie.companion;

import com.brownie.companion.client.model.BrownieModel;
import com.brownie.companion.client.render.BrownieRenderer;
import com.brownie.companion.entity.BrownieEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class BrownieCompanionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(BrownieModel.LAYER_LOCATION, BrownieModel::createBodyLayer);
        EntityRenderers.register(BrownieEntities.BROWNIE, BrownieRenderer::new);
    }
}
