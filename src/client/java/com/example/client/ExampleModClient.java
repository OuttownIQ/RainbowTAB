package com.example.client;

import com.example.client.config.RainbowConfig;
import com.example.client.gui.RainbowMenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
private static KeyMapping openMenuKey;

@Override
public void onInitializeClient() {
    RainbowConfig.load();

    openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "Открыть меню Rainbow Client",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "Rainbow Client 2.0"
    ));

    ClientTickEvents.END_CLIENT_TICK.register(client -> {
        while (openMenuKey.consumeClick()) {
            client.setScreen(new RainbowMenuScreen());
        }
    });
}
}
