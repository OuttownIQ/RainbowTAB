package com.example.client.mixin;

import com.example.client.config.RainbowConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CritParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

@Mixin(CritParticle.class)
public abstract class CritParticleMixin extends TextureSheetParticle {

protected CritParticleMixin(ClientLevel level, double x, double y, double z) {
    super(level, x, y, z);
}

@Inject(method = "<init>", at = @At("RETURN"))
private void makeCustomCrit(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, CallbackInfo ci) {
    RainbowConfig cfg = RainbowConfig.INSTANCE;
    if (!cfg.modEnabled || !cfg.rainbowCrits) return;

    int rgb;
    if (cfg.critColorMode == 0) {
        float hue = (System.currentTimeMillis() % 2000L) / 2000.0f;
        rgb = Color.HSBtoRGB(hue, 0.9f, 1.0f);
    } else if (cfg.critColorMode == 1) {
        rgb = 0xA020F0; // Неоново-фиолетовый
    } else {
        rgb = 0xFFFFFF; // Ярко-белый
    }

    float r = ((rgb >> 16) & 0xFF) / 255.0f;
    float g = ((rgb >> 8) & 0xFF) / 255.0f;
    float b = (rgb & 0xFF) / 255.0f;

    this.setColor(r, g, b);
}
}
