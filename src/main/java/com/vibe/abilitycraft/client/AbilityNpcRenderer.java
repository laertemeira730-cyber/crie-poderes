package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.ability.AbilityNpc;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AbilityNpcRenderer extends HumanoidMobRenderer<AbilityNpc, PlayerModel<AbilityNpc>> {

    private static final ResourceLocation STEVE_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/player/wide/steve.png");

    public AbilityNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(AbilityNpc entity) {
        return STEVE_TEXTURE;
    }
}
