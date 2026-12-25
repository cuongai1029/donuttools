package com.example.gamblekeybind;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only keybind state holder.
 * F6 = Left, F7 = Right, F8 = Random/reset.
 * This only stores a local selection; it does not affect server-side game results.
 */
public class GambleKeybind implements ClientModInitializer {
    private static KeyMapping leftKey;
    private static KeyMapping rightKey;
    private static KeyMapping resetKey;

    /** 0 = Random, 1 = Left, 2 = Right. */
    public static int selectedSide = 0;

    @Override
    public void onInitializeClient() {
        leftKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.gamblekeybind.left",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F6,
                KeyMapping.Category.MISC
        ));

        rightKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.gamblekeybind.right",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F7,
                KeyMapping.Category.MISC
        ));

        resetKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.gamblekeybind.reset",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (leftKey.consumeClick()) selectedSide = 1;
            while (rightKey.consumeClick()) selectedSide = 2;
            while (resetKey.consumeClick()) selectedSide = 0;
        });
    }
}
