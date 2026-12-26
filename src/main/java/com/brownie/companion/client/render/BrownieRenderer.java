package com.brownie.companion.client.render;

import com.brownie.companion.entity.BrownieEntity;
import com.brownie.companion.client.model.BrownieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public final class BrownieRenderer extends MobRenderer<BrownieEntity, BrownieRenderState, BrownieModel> {
    private static final Identifier DEFAULT_TEXTURE =
            Identifier.fromNamespaceAndPath("brownie", "textures/entity/brownie_default.png");
    private static final Identifier WINTER_TEXTURE =
            Identifier.fromNamespaceAndPath("brownie", "textures/entity/brownie_winter.png");
    private static final Identifier AUTUMN_TEXTURE =
            Identifier.fromNamespaceAndPath("brownie", "textures/entity/brownie_autumn.png");

    public BrownieRenderer(EntityRendererProvider.Context context) {
        super(context, new BrownieModel(context.bakeLayer(BrownieModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public BrownieRenderState createRenderState() {
        return new BrownieRenderState();
    }

    @Override
    public void extractRenderState(BrownieEntity entity, BrownieRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.coatStyle = entity.getCoatStyle();
        state.mood = entity.getMood();
        state.playful = entity.isPlayful();
        state.grooming = entity.isGrooming();
        state.weatherReaction = entity.getWeatherReaction();
        state.sheltering = entity.isSeekingShelter();
        state.dayResting = entity.isDayResting();
        state.trick = entity.getCurrentTrick();
    }

    @Override
    public Identifier getTextureLocation(BrownieRenderState state) {
        return switch (state.coatStyle) {
            case 1 -> WINTER_TEXTURE;
            case 2 -> AUTUMN_TEXTURE;
            default -> DEFAULT_TEXTURE;
        };
    }
}
