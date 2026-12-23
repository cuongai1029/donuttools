package com.mrdon.dtgames;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrdon.dtgames.ui.DtScreen;
import com.mrdon.dtgames.ui.Session;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DtGamesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GameConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("dtg").executes(ctx -> {
                    Minecraft client = Minecraft.getInstance();
                    client.schedule(() -> client.setScreen(new DtScreen()));
                    return 1;
                }).then(ClientCommands.literal("twitch").then(ClientCommands.argument("channel",
                        com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
                    String channel = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "channel");
                    Minecraft client = Minecraft.getInstance();
                    TwitchChat.connect(channel,
                            name -> client.execute(() -> { if (Session.listening) Session.addPlayer(name); }),
                            text -> client.execute(() -> {
                                if (client.player != null) client.gui.getChat().addClientSystemMessage(
                                        net.minecraft.network.chat.Component.literal(text));
                            }));
                    return 1;
                })))));

        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.donuttools_games.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("donuttools-games", "main"))));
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
