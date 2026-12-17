package com.example.client.mixin;

import com.example.client.config.RainbowConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

@Mixin(CustomHeadLayer.class)
public abstract class ChinaHatMixin<T extends LivingEntity, M extends PlayerModel<T>> {

@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
private void renderChinaHat(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
    RainbowConfig cfg = RainbowConfig.INSTANCE;
    if (!cfg.modEnabled || !cfg.chinaHatEnabled) return;
    if (!(entity instanceof AbstractClientPlayer player)) return;
    if (player != Minecraft.getInstance().player) return;

    int baseRgb = cfg.hatColor;
    if (baseRgb == -1) {
        float hue = (System.currentTimeMillis() % 3000L) / 3000.0f;
        baseRgb = Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
    }

    float r = ((baseRgb >> 16) & 0xFF) / 255.0f;
    float g = ((baseRgb >> 8) & 0xFF) / 255.0f;
    float b = (baseRgb & 0xFF) / 255.0f;

    poseStack.pushPose();

    if (player.isCrouching()) {
        poseStack.translate(0.0F, 0.25F, 0.0F);
    }
    poseStack.mulPose(Axis.YP.rotationDegrees(netHeadYaw));
    poseStack.mulPose(Axis.XP.rotationDegrees(headPitch));
    poseStack.translate(0.0F, -0.52F, 0.0F);

    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.disableCull();
    RenderSystem.setShader(GameRenderer::getPositionColorShader);

    Matrix4f matrix = poseStack.last().pose();
    Tesselator tesselator = Tesselator.getInstance();

    float radius = 0.65f;
    float height = 0.35f;
    int segments = 36;

    BufferBuilder cone = tesselator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
    cone.addVertex(matrix, 0.0f, -height, 0.0f).setColor(r, g, b, cfg.hatAlpha);
    for (int i = 0; i <= segments; i++) {
        double angle = 2.0 * Math.PI * i / segments;
        float x = (float) (Math.cos(angle) * radius);
        float z = (float) (Math.sin(angle) * radius);
        cone.addVertex(matrix, x, 0.0f, z).setColor(r * 0.7f, g * 0.7f, b * 0.7f, cfg.hatAlpha * 0.85f);
    }
    BufferUploader.drawWithShader(cone.buildOrThrow());

    BufferBuilder outline = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
    for (int i = 0; i <= segments; i++) {
        double angle = 2.0 * Math.PI * i / segments;
        float x = (float) (Math.cos(angle) * radius);
        float z = (float) (Math.sin(angle) * radius);
        outline.addVertex(matrix, x, 0.0f, z).setColor(Math.min(1.0f, r + 0.25f), Math.min(1.0f, g + 0.25f), Math.min(1.0f, b + 0.25f), 0.9f);
    }
    BufferUploader.drawWithShader(outline.buildOrThrow());

    RenderSystem.enableCull();
    RenderSystem.disableBlend();
    poseStack.popPose();
}
}
