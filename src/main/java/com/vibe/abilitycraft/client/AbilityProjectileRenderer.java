package com.vibe.abilitycraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.ability.AbilityProjectile;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class AbilityProjectileRenderer extends EntityRenderer<AbilityProjectile> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AbilityCraft.MOD_ID, "textures/entity/ability_orb.png");

    public AbilityProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(AbilityProjectile entity) {
        return TEXTURE;
    }

    @Override
    public void render(AbilityProjectile entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float scale = 0.45F + Mth.sin((entity.tickCount + partialTicks) * 0.3F) * 0.08F;
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(
                Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.scale(scale, scale, scale);

        int color = entity.getColor();
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        var consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(entity)));
        quad(consumer, matrix, normal, r, g, b, 0, 1, 0, 1);
        quad(consumer, matrix, normal, r, g, b, 0, 1, 1, 0);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void quad(com.mojang.blaze3d.vertex.VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                      float r, float g, float b, float u0, float u1, float v0, float v1) {
        consumer.vertex(matrix, -0.5F, -0.5F, 0.0F).color(r, g, b, 1.0F)
                .uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(matrix, 0.5F, -0.5F, 0.0F).color(r, g, b, 1.0F)
                .uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(matrix, 0.5F, 0.5F, 0.0F).color(r, g, b, 1.0F)
                .uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(matrix, -0.5F, 0.5F, 0.0F).color(r, g, b, 1.0F)
                .uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 1, 0).endVertex();
    }
}
