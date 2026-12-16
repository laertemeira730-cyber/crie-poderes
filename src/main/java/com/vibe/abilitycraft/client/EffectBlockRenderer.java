package com.vibe.abilitycraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vibe.abilitycraft.ability.EffectBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

public class EffectBlockRenderer extends EntityRenderer<EffectBlockEntity> {

    private final BlockRenderDispatcher dispatcher;

    public EffectBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.dispatcher = Minecraft.getInstance().getBlockRenderer();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(EffectBlockEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockState state = entity.getRenderState();
        if (state != null) {
            poseStack.pushPose();
            poseStack.translate(-0.5, 0.0, -0.5);
            this.dispatcher.renderSingleBlock(state, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EffectBlockEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
