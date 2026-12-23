package com.mrdon.donuttools;

import com.mrdon.donuttools.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SafetyGuard {
    private static final Logger LOG = LoggerFactory.getLogger("DonutTools");

    private static final Pattern PRICE = Pattern.compile(
            "(?i)(?:price|cost|buy\\s*(?:now|for)?)\\s*[:\\-]?\\s*\\$?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?\\s*[kmbt]?)\\b");
    private static final Pattern DOLLAR = Pattern.compile(
            "\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kKmMbBtT])?(?![A-Za-z0-9])");

    /** True while the mod itself re-sends a confirmed command. */
    private static volatile boolean bypass = false;

    public record Pending(boolean pay, String what, double amount, double limit,
                          String command, int containerId, int slotIndex, int button, boolean shift) {}

    private SafetyGuard() {}

    public static void init() {
        SafetyConfig.load();

        ClientSendMessageEvents.ALLOW_COMMAND.register(SafetyGuard::allowCommand);

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?> acs) {
                ScreenMouseEvents.allowMouseClick(screen)
                        .register((s, mx, my, btn) -> allowClick(acs, btn));
            }
        });

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> SafetyCommand.register(dispatcher));
    }

    // ---------------------------------------------------------------- /pay guard

    private static boolean allowCommand(String command) {
        String[] a = command.trim().split("\\s+");
        if (a.length == 0) return true;
        String root = a[0].toLowerCase(Locale.ROOT);
        int colon = root.indexOf(':');
        if (colon >= 0) root = root.substring(colon + 1);

        if (root.equals("sell")) SafetyFilter.noteSellCommand();

        if (bypass || !SafetyConfig.enabled || SafetyConfig.payLimit <= 0) return true;
        if (root.equals("pay") && a.length >= 3) {
            double amount = Money.parse(a[2]);
            if (!Double.isNaN(amount) && amount > SafetyConfig.payLimit) {
                Pending p = new Pending(true, "Send money to " + a[1], amount, SafetyConfig.payLimit,
                        command, 0, 0, 0, false);
                Minecraft mc = Minecraft.getInstance();
                // Open on the next tick: the chat screen closes right after this event returns.
                mc.schedule(() -> mc.setScreen(new SafetyConfirmScreen(p, mc.screen)));
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- buy guard

    private static boolean allowClick(AbstractContainerScreen<?> screen, int button) {
        if (bypass || !SafetyConfig.enabled || SafetyConfig.buyLimit <= 0) return true;
        if (button != 0 && button != 1) return true;
        try {
            Minecraft mc = Minecraft.getInstance();
            Slot slot = ((AbstractContainerScreenAccessor) screen).donuttools$getHoveredSlot();
            if (slot == null || !slot.hasItem()) return true;

            ItemStack stack = slot.getItem();
            String text = tooltipText(mc, stack);
            double price = findPrice(text);
            if (price <= 0 || price <= SafetyConfig.buyLimit) return true;

            String reason = SafetyFilter.skipReason(mc, screen, slot, text);
            if (reason != null) {
                LOG.info("[DonutTools] safety skip ({}): {} price={}", reason,
                        stack.getHoverName().getString(), Money.format(price));
                return true;
            }

            Pending p = new Pending(false, stack.getHoverName().getString(), price, SafetyConfig.buyLimit,
                    null, screen.getMenu().containerId, slot.index, button, Screen.hasShiftDown());
            mc.schedule(() -> mc.setScreen(new SafetyConfirmScreen(p, screen)));
            return false;
        } catch (Throwable t) {
            LOG.warn("[DonutTools] buy guard failed, click allowed", t);
            return true;
        }
    }

    private static String tooltipText(Minecraft mc, ItemStack stack) {
        List<Component> lines = stack.getTooltipLines(Item.TooltipContext.EMPTY, mc.player, TooltipFlag.NORMAL);
        StringBuilder sb = new StringBuilder();
        for (Component c : lines) sb.append(c.getString()).append('\n');
        return sb.toString();
    }

    static double findPrice(String text) {
        Matcher m = PRICE.matcher(text);
        if (m.find()) {
            double v = Money.parse(m.group(1));
            if (!Double.isNaN(v) && v > 0) return v;
        }
        m = DOLLAR.matcher(text);
        if (m.find()) {
            double v = Money.parse(m.group(1) + (m.group(2) == null ? "" : m.group(2)));
            if (!Double.isNaN(v) && v > 0) return v;
        }
        return 0;
    }

    // ---------------------------------------------------------------- confirm

    /** Runs the action that was held back, after the player pressed Confirm. */
    static void confirm(Pending p) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        if (p.pay()) {
            bypass = true;
            try {
                player.connection.sendCommand(p.command());
            } finally {
                bypass = false;
            }
            return;
        }

        if (mc.gameMode == null || player.containerMenu.containerId != p.containerId()) {
            message("Spending safety: could not repeat the action, please do it again.");
            return;
        }
        ClickType type = p.shift() ? ClickType.QUICK_MOVE : ClickType.PICKUP;
        mc.gameMode.handleInventoryMouseClick(p.containerId(), p.slotIndex(), p.button(), type, player);
    }

    static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) mc.gui.getChat().addMessage(Component.literal(text));
    }
}
