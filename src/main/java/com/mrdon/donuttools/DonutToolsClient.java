package com.mrdon.donuttools;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrdon.donuttools.ui.DtScreen;
import com.mrdon.donuttools.ui.Session;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DonutToolsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SafetyGuard.init();

        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.donuttools.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("donuttools", "main"))));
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
