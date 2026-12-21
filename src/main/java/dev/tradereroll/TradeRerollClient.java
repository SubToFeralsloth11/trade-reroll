package dev.tradereroll;

import com.mojang.blaze3d.platform.InputConstants;
import dev.tradereroll.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;

public final class TradeRerollClient implements ClientModInitializer {
    private static final int BUTTON_HEIGHT = 18;
    private static final int REROLL_WIDTH = 60;
    private static final int LOCK_WIDTH = 50;

    private static final KeyMapping REROLL_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.tradereroll.reroll", InputConstants.KEY_R, KeyMapping.Category.INVENTORY));

    private static final Tooltip REROLL_TIP = Tooltip.create(Component.translatable("tradereroll.reroll.tooltip"));
    private static final Tooltip REROLL_LOCKED_TIP = Tooltip.create(Component.translatable("tradereroll.reroll.locked"));
    private static final Tooltip LOCK_TIP = Tooltip.create(Component.translatable("tradereroll.lock.tooltip"));
    private static final Tooltip UNLOCK_TIP = Tooltip.create(Component.translatable("tradereroll.unlock.tooltip"));

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof MerchantScreen merchant)) return;
            MerchantMenu menu = merchant.getMenu();
            TradeMenuAccess access = (TradeMenuAccess) menu;
            AbstractContainerScreenAccessor pos = (AbstractContainerScreenAccessor) merchant;
            // Row just above the top-right corner of the trading window.
            int right = pos.tradereroll$leftPos() + pos.tradereroll$imageWidth();
            int y = pos.tradereroll$topPos() - BUTTON_HEIGHT - 2;

            Button lock = Button.builder(Component.translatable("tradereroll.lock"), b -> click(client, menu, TradeReroll.LOCK_BUTTON))
                    .bounds(right - LOCK_WIDTH, y, LOCK_WIDTH, BUTTON_HEIGHT).build();
            Button reroll = Button.builder(Component.translatable("tradereroll.reroll"), b -> click(client, menu, TradeReroll.REROLL_BUTTON))
                    .bounds(right - LOCK_WIDTH - 2 - REROLL_WIDTH, y, REROLL_WIDTH, BUTTON_HEIGHT).build();
            boolean[] shown = {false};

            Runnable refresh = () -> {
                // Only villagers get the buttons: wandering traders have no progress bar. The flag arrives with
                // the offers packet just after the screen opens, so the buttons are added on the first tick it is set.
                if (!shown[0] && menu.showProgressBar()) {
                    shown[0] = true;
                    Screens.getWidgets(screen).add(reroll);
                    Screens.getWidgets(screen).add(lock);
                }
                boolean locked = access.tradereroll$locked();
                reroll.active = !locked;
                reroll.setTooltip(locked ? REROLL_LOCKED_TIP : REROLL_TIP);
                lock.setMessage(Component.translatable(locked ? "tradereroll.unlock" : "tradereroll.lock"));
                lock.setTooltip(locked ? UNLOCK_TIP : LOCK_TIP);
            };
            refresh.run();
            ScreenEvents.afterTick(screen).register(s -> refresh.run());
            ScreenKeyboardEvents.afterKeyPress(screen).register((s, key) -> {
                if (REROLL_KEY.matches(key) && menu.showProgressBar() && !access.tradereroll$locked()) {
                    click(client, menu, TradeReroll.REROLL_BUTTON);
                }
            });
        });
    }

    private static void click(Minecraft client, MerchantMenu menu, int buttonId) {
        client.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
    }
}
