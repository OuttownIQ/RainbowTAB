package com.example.client.mixin;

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
    Minecraft client = Minecraft.getInstance();
    if (client.player != null && entry.getProfile().getId().equals(client.player.getUUID())) {
        MutableComponent result = Component.empty();
        String prefix = "[ENDWARRIORS] ";
        long time = System.currentTimeMillis();

        for (int i = 0; i < prefix.length(); i++) {
            float hue = ((time % 3000L) / 3000.0f - (i * 0.04f)) % 1.0f;
            if (hue < 0) hue += 1.0f;
            int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;

            result.append(Component.literal(String.valueOf(prefix.charAt(i)))
                    .withStyle(style -> style.withColor(rgb).withBold(true)));
        }

        result.append(cir.getReturnValue());
        cir.setReturnValue(result);
    }
}
}
