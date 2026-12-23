package com.mrdon.donuttools;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrdon.donuttools.ui.DtScreen;
import com.mrdon.donuttools.ui.Session;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class DonutToolsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SafetyGuard.init();

        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donuttools.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.donuttools"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new DtScreen());
            }
        });

        // "!join <IGN>" in chat adds a player to the mini game lobby.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Session.onChat(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) ->
                Session.onChat(message.getString()));
    }
}
