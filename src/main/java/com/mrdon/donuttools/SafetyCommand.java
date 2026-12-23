package com.mrdon.donuttools;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import com.mrdon.donuttools.ui.DtScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class SafetyCommand {
    private SafetyCommand() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        for (String name : new String[]{"dt", "donuttools"}) {
            d.register(ClientCommandManager.literal(name).executes(c -> {
                Minecraft mc = Minecraft.getInstance();
                // open on the next tick, after the chat screen has closed
                mc.schedule(() -> mc.setScreen(new DtScreen()));
                return 1;
            }));
        }
        d.register(ClientCommandManager.literal("dtsafe")
                .executes(c -> status(c))
                .then(ClientCommandManager.literal("on").executes(c -> {
                    SafetyConfig.enabled = true;
                    SafetyConfig.save();
                    return status(c);
                }))
                .then(ClientCommandManager.literal("off").executes(c -> {
                    SafetyConfig.enabled = false;
                    SafetyConfig.save();
                    return status(c);
                }))
                .then(ClientCommandManager.literal("buy")
                        .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                                .executes(c -> setLimit(c, true))))
                .then(ClientCommandManager.literal("pay")
                        .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                                .executes(c -> setLimit(c, false))))
                .then(ClientCommandManager.literal("delay")
                        .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 30))
                                .executes(c -> {
                                    SafetyConfig.delay = IntegerArgumentType.getInteger(c, "seconds");
                                    SafetyConfig.save();
                                    return status(c);
                                }))));
    }

    private static int setLimit(CommandContext<FabricClientCommandSource> c, boolean buy) {
        double v = Money.parse(StringArgumentType.getString(c, "amount"));
        if (Double.isNaN(v)) {
            c.getSource().sendFeedback(Component.literal("Invalid amount. Examples: 50m, 1.5b, 250k, off"));
            return 0;
        }
        if (buy) SafetyConfig.buyLimit = v;
        else SafetyConfig.payLimit = v;
        SafetyConfig.save();
        return status(c);
    }

    private static int status(CommandContext<FabricClientCommandSource> c) {
        c.getSource().sendFeedback(Component.literal(
                "Spending safety: " + (SafetyConfig.enabled ? "ON" : "OFF")
                        + " | buy warning > " + Money.format(SafetyConfig.buyLimit)
                        + " | pay confirm > " + Money.format(SafetyConfig.payLimit)
                        + " | confirm delay " + SafetyConfig.delay + "s"));
        c.getSource().sendFeedback(Component.literal(
                "Set with /dtsafe buy <amount|off>, /dtsafe pay <amount|off>, /dtsafe delay <1-30>, /dtsafe on|off"));
        return 1;
    }
}
