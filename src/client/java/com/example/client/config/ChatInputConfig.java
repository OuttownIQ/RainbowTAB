package com.example.client.mixin;

import com.example.client.config.ChatInputConfig;
import com.example.client.config.RainbowConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatInputMixin extends Screen {

@Shadow protected EditBox input;

@Unique private long openTimestamp;
@Unique private boolean closing = false;
@Unique private long closeTimestamp;
@Unique private int lastTextLen = 0;
@Unique private long lastTypeTime = 0L;

protected ChatInputMixin(Component title) {
    super(title);
}

@Inject(method = "init", at = @At("TAIL"))
private void onChatInit(CallbackInfo ci) {
    this.openTimestamp = System.currentTimeMillis();
    this.closing = false;
    if (this.input != null && RainbowConfig.INSTANCE.modEnabled && ChatInputConfig.INSTANCE.enabled) {
        this.input.setBordered(false);
        this.input.setX(14);
        this.input.setY(this.height - 17);
        this.input.setWidth(this.width - 28);
    }
}

@Override
public void onClose() {
    ChatInputConfig cfg = ChatInputConfig.INSTANCE;
    if (RainbowConfig.INSTANCE.modEnabled && cfg.enabled && !this.closing) {
        this.closing = true;
        this.closeTimestamp = System.currentTimeMillis();
        return;
    }
    super.onClose();
}

@Redirect(
        method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V")
)
private void cancelDefaultBlackBar(GuiGraphics gui, int x1, int y1, int x2, int y2, int color) {
    if (!RainbowConfig.INSTANCE.modEnabled || !ChatInputConfig.INSTANCE.enabled) {
        gui.fill(x1, y1, x2, y2, color);
    }
}

@Inject(method = "render", at = @At("HEAD"))
private void renderGlassCapsule(GuiGraphics gui, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
    ChatInputConfig cfg = ChatInputConfig.INSTANCE;
    if (!RainbowConfig.INSTANCE.modEnabled || !cfg.enabled || this.input == null) return;

    long now = System.currentTimeMillis();
    float duration = 220.0f / Math.max(0.2f, cfg.animSpeed);

    float progress;
    if (this.closing) {
        float t = Math.min(1.0f, (now - this.closeTimestamp) / duration);
        progress = 1.0f - (t * t);
        if (t >= 1.0f && this.minecraft != null) {
            this.minecraft.setScreen(null);
            return;
        }
    } else {
        float t = Math.min(1.0f, (now - this.openTimestamp) / duration);
        progress = 1.0f - (float) Math.pow(1.0f - t, 3);
    }

    String currentVal = this.input.getValue();
    if (currentVal.length() != this.lastTextLen) {
        this.lastTextLen = currentVal.length();
        this.lastTypeTime = now;
    }
    float typePulse = Math.max(0.0f, 1.0f - (now - this.lastTypeTime) / 250.0f);

    int yOffset = (int) ((1.0f - progress) * 24);
    int capX = 8;
    int capY = this.height - 24 + yOffset;
    int capW = this.width - 16;
    int capH = 18;
    int radius = capH / 2;

    this.input.setY(capY + 5);

    int glowRgb = cfg.glowColor & 0xFFFFFF;

    for (int spread = 3; spread >= 1; spread--) {
        int glowAlpha = (int) (((0.10f + typePulse * 0.08f) * (4 - spread) / 3.0f) * progress * 255);
        drawCapsule(gui, capX - spread, capY - spread, capW + spread * 2, capH + spread * 2, radius + spread, (glowAlpha << 24) | glowRgb);
    }

    int glassAlpha = (int) (cfg.glassAlpha * progress * 255);
    drawCapsule(gui, capX, capY, capW, capH, radius, (glassAlpha << 24) | 0x161322);

    int rimAlpha = (int) ((0.35f + typePulse * 0
                    drawCapsuleOutline(gui, capX, capY, capW, capH, radius, (rimAlpha << 24) | glowRgb);
}

@Unique
private void drawCapsule(GuiGraphics gui, int x, int y, int w, int h, int r, int color) {
    for (int dy = 0; dy < h; dy++) {
        float distY = (dy + 0.5f) - r;
        int inset = 0;
        if (Math.abs(distY) < r) {
            float chord = (float) Math.sqrt(Math.max(0, r * r - distY * distY));
            inset = Math.max(0, Math.round(r - chord));
        }
        gui.fill(x + inset, y + dy, x + w - inset, y + dy + 1, color);
    }
}

@Unique
private void drawCapsuleOutline(GuiGraphics gui, int x, int y, int w, int h, int r, int color) {
    for (int dy = 0; dy < h; dy++) {
        float distY = (dy + 0.5f) - r;
        int inset = 0;
        if (Math.abs(distY) < r) {
            float chord = (float) Math.sqrt(Math.max(0, r * r - distY * distY));
            inset = Math.max(0, Math.round(r - chord));
        }
        if (dy == 0 || dy == h - 1) {
            gui.fill(x + inset, y + dy, x + w - inset, y + dy + 1, color);
        } else {
            gui.fill(x + inset, y + dy, x + inset + 1, y + dy + 1, color);
            gui.fill(x + w - inset - 1, y + dy, x + w - inset, y + dy + 1, color);
        }
    }
}       
