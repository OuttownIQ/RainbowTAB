package com.example.client.mixin;

import com.example.client.config.RainbowConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;

@Mixin(PlayerTabOverlay.class)
public class ExampleClientMixin {

@Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
private void addRainbowPrefix(PlayerInfo entry, CallbackInfoReturnable<Component> cir) {
    RainbowConfig cfg = RainbowConfig.INSTANCE;
    if (!cfg.modEnabled || !cfg.tabEnabled) return;

    Minecraft client = Minecraft.getInstance();
    if (client.player != null && entry.getProfile().getId().equals(client.player.getUUID())) {
        MutableComponent result = Component.empty();

        if (cfg.useAsPrefix && !cfg.customText.isEmpty()) {
            result.append(applyGradient(cfg.customText, cfg.boldPrefix, cfg));
        }

        Component baseName = cir.getReturnValue();
        if (cfg.rainbowNickname) {
            result.append(applyGradient(baseName.getString(), false, cfg));
        } else {
            MutableComponent nick = baseName.copy().withStyle(style -> style.withBold(false));
            if (cfg.chatGrayNick) {
                nick = nick.withStyle(style -> style.withColor(ChatFormatting.GRAY));
            }
            result.append(nick);
        }

        cir.setReturnValue(result);
    }
}

private Component applyGradient(String text, boolean bold, RainbowConfig cfg) {
    MutableComponent out = Component.empty();
    long time = System.currentTimeMillis();
    int speed = Math.max(500, cfg.animationSpeed);

    for (int i = 0; i < text.length(); i++) {
        final int rgb;
        if (cfg.colorMode == 0) {
            float hue = ((time % speed) / (float) speed - (i * 0.04f)) % 1.0f;
            if (hue < 0) hue += 1.0f;
            rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
        } else if (cfg.colorMode == 1) {
            float wave = (float) (Math.sin((time / (double) speed) * Math.PI * 2 - i * 0.35) * 0.5 + 0.5);
            rgb = lerpColor(cfg.primaryColor, cfg.secondaryColor, wave);
        } else {
            rgb = cfg.primaryColor;
        }

        out.append(Component.literal(String.valueOf(text.charAt(i)))
                .withStyle(style -> style.withColor(rgb).withBold(bold)));
    }
    return out;
}

private int lerpColor(int c1, int c2, float t) {
    int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
    int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
    int r = (int) (r1 + (r2 - r1) * t);
    int g = (int) (g1 + (g2 - g1) * t);
    int b = (int) (b1 + (b2 - b1) * t);
    return (r << 16) | (g << 8) | b;
}
}
