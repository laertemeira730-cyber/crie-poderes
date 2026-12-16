package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.ability.ZoneEffectEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public class ZoneEffectRenderer extends EntityRenderer<ZoneEffectEntity> {

    public ZoneEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(ZoneEffectEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
