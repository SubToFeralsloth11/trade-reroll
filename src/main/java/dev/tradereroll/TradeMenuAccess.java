package dev.tradereroll;

import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;

/** Added to MerchantMenu by MerchantMenuMixin. */
public interface TradeMenuAccess {
    Merchant tradereroll$trader();

    MerchantContainer tradereroll$tradeContainer();

    /** Synced from the server through a menu data slot; always false on servers without this mod. */
    boolean tradereroll$locked();
}
