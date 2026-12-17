package com.example.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;

@Mixin(PlayerListHud.class)
public class ExampleClientMixin {

@Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
private void addRainbowPrefix(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
    MinecraftClient client = MinecraftClient.getInstance();
    if (client.player != null && entry.getProfile().getId().equals(client.player.getUuid())) {
        MutableText result = Text.empty();
        String prefix = "[ENDWARRIORS] ";
        long time = System.currentTimeMillis();

        for (int i = 0; i < prefix.length(); i++) {
            float hue = ((time % 3000L) / 3000.0f - (i * 0.04f)) % 1.0f;
            if (hue < 0) hue += 1.0f;
            int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;

            result.append(Text.literal(String.valueOf(prefix.charAt(i)))
                    .styled(style -> style.withColor(rgb).withBold(true)));
        }

        result.append(cir.getReturnValue());
        cir.setReturnValue(result);
    }
}
}    
