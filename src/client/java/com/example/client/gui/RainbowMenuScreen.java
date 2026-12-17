package com.example.client.gui;

import com.example.client.config.RainbowConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;

public class RainbowMenuScreen extends Screen {
private int currentTab = 0;
private final String[] tabNames = {
"RainbowTAB", "Chat", "Combat Visuals", "GUI Animations", "Cosmetics", "General"
};
private EditBox prefixInput;

public RainbowMenuScreen() {
    super(Component.literal("Rainbow Client 2.0"));
}

@Override
protected void init() {
    super.init();
    RainbowConfig cfg = RainbowConfig.INSTANCE;

    int boxWidth = 440;
    int boxHeight = 250;
    int left = (this.width - boxWidth) / 2;
    int top = (this.height - boxHeight) / 2;

    for (int i = 0; i < tabNames.length; i++) {
        final int tabIndex = i;
        this.addRenderableWidget(Button.builder(
                Component.literal((currentTab == i ? "▶ " : "") + tabNames[i]),
                btn -> {
                    this.currentTab = tabIndex;
                    this.rebuildWidgets();
                })
                .bounds(left + 10, top + 35 + (i * 28), 115, 22)
                .build()
        );
    }

    int contentX = left + 140;
    int contentY = top + 38;
    int btnW = 280;

    switch (currentTab) {
        case 0 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Показывать в TAB: " + state(cfg.tabEnabled)),
                    btn -> { cfg.tabEnabled = !cfg.tabEnabled; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Показывать в чате: " + state(cfg.chatPrefixEnabled)),
                    btn -> { cfg.chatPrefixEnabled = !cfg.chatPrefixEnabled; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 25, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Жирный префикс: " + state(cfg.boldPrefix)),
                    btn -> { cfg.boldPrefix = !cfg.boldPrefix; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 50, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Градиент для ника: " + state(cfg.rainbowNickname)),
                    btn -> { cfg.rainbowNickname = !cfg.rainbowNickname; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 75, btnW, 20).build());

            String[] modes = {"Smooth Rainbow", "Custom Gradient (Фиол-Син)", "Static Фиолетовый"};
            this.addRenderableWidget(Button.builder(
                    Component.literal("Режим: " + modes[cfg.colorMode]),
                    btn -> { cfg.colorMode = (cfg.colorMode + 1) % 3; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 100, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Скорость анимации: " + (cfg.animationSpeed / 1000.0) + " сек"),
                    btn -> {
                        cfg.animationSpeed = cfg.animationSpeed <= 1000 ? 5000 : cfg.animationSpeed - 1000;
                        RainbowConfig.save();
                        this.rebuildWidgets();
                    })
                    .bounds(contentX, contentY + 125, btnW, 20).build());

            this.prefixInput = new EditBox(this.font, contentX, contentY + 152, btnW, 20, Component.literal("Текст префикса"));
            this.prefixInput.setMaxLength(32);
            this.prefixInput.setValue(cfg.customText);
            this.prefixInput.setResponder(val -> {
                cfg.customText = val;
                RainbowConfig.save();
            });
            this.
              addRenderableWidget(this.prefixInput);
        }
        case 1 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Серый ник (&7) в TAB: " + state(cfg.chatGrayNick)),
                    btn -> { cfg.chatGrayNick = !cfg.chatGrayNick; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("RGB-градиент сообщений: " + state(cfg.chatGradientEnabled)),
                    btn -> { cfg.chatGradientEnabled = !cfg.chatGradientEnabled; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 26, btnW, 20).build());
        }
        case 2 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Цветные криты при ударе: " + state(cfg.rainbowCrits)),
                    btn -> { cfg.rainbowCrits = !cfg.rainbowCrits; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());

            String[] critModes = {"Радужный перелив", "Неоново-фиолетовый", "Ярко-белый"};
            this.addRenderableWidget(Button.builder(
                    Component.literal("Цвет критов: " + critModes[cfg.critColorMode]),
                    btn -> { cfg.critColorMode = (cfg.critColorMode + 1) % 3; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 26, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Количество частиц: x" + cfg.critParticleCount),
                    btn -> { cfg.critParticleCount = (cfg.critParticleCount % 3) + 1; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 52, btnW, 20).build());
        }
        case 3 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Плавное открытие GUI: " + state(cfg.guiAnimations)),
                    btn -> { cfg.guiAnimations = !cfg.guiAnimations; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());
        }
        case 4 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Китайская шляпа (China Hat): " + state(cfg.chinaHatEnabled)),
                    btn -> { cfg.chinaHatEnabled = !cfg.chinaHatEnabled; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());

            String hatColorName = cfg.hatColor == 0x8C8C94 ? "Серый (Visual)" : (cfg.hatColor == 0x9B59B6 ? "Фиолетовый" : "Радужный");
            this.addRenderableWidget(Button.builder(
                    Component.literal("Цвет шляпы: " + hatColorName),
                    btn -> {
                        if (cfg.hatColor == 0x8C8C94) cfg.hatColor = 0x9B59B6;
                        else if (cfg.hatColor == 0x9B59B6) cfg.hatColor = -1;
                        else cfg.hatColor = 0x8C8C94;
                        RainbowConfig.save();
                        this.rebuildWidgets();
                    })
                    .bounds(contentX, contentY + 26, btnW, 20).build());
        }
        case 5 -> {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Весь мод включен: " + state(cfg.modEnabled)),
                    btn -> { cfg.modEnabled = !cfg.modEnabled; RainbowConfig.save(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY, btnW, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Сбросить все настройки"),
                    btn -> { RainbowConfig.reset(); this.rebuildWidgets(); })
                    .bounds(contentX, contentY + 30, btnW, 20).build());
        }
    }
}

private String state(boolean val) {
    return val ? "§aВКЛ" : "§cВЫКЛ";
}

@Override
  public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
    this.renderBackground(gui, mouseX, mouseY, partialTick);

    int boxWidth = 440;
    int boxHeight = 250;
    int left = (this.width - boxWidth) / 2;
    int top = (this.height - boxHeight) / 2;

    gui.fill(left - 2, top - 2, left + boxWidth + 2, top + boxHeight + 2, 0xFF8E44AD);
    gui.fill(left, top, left + boxWidth, top + boxHeight, 0xE614121D);
    gui.fill(left, top, left + boxWidth, top + 26, 0xFF241934);

    gui.drawString(this.font, "§d§lRAINBOW CLIENT 2.0 §7| " + tabNames[currentTab], left + 12, top + 9, 0xFFFFFF);

    if (currentTab == 0) {
        gui.drawString(this.font, "§7Предпросмотр:", left + 140, top + 215, 0xAAAAAA);
        drawPreviewText(gui, RainbowConfig.INSTANCE.customText, left + 225, top + 215);
    }

    super.render(gui, mouseX, mouseY, partialTick);
}

private void drawPreviewText(GuiGraphics gui, String text, int x, int y) {
    long time = System.currentTimeMillis();
    int curX = x;
    for (int i = 0; i < text.length(); i++) {
        float hue = ((time % 3000L) / 3000.0f - (i * 0.04f)) % 1.0f;
        if (hue < 0) hue += 1.0f;
        int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
        String ch = String.valueOf(text.charAt(i));
        gui.drawString(this.font, ch, curX, y, 0xFF000000 | rgb);
        curX += this.font.width(ch);
    }
}

@Override
public boolean isPauseScreen() {
    return false;
}
}
