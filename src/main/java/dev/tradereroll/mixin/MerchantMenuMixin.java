package dev.tradereroll.mixin;

import dev.tradereroll.TradeMenuAccess;
import dev.tradereroll.LockDataSlot;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantMenu.class)
abstract class MerchantMenuMixin extends AbstractContainerMenu implements TradeMenuAccess {
    @Shadow @Final private Merchant trader;
    @Shadow @Final private MerchantContainer tradeContainer;

    @Unique private DataSlot tradereroll$lockSlot;

    private MerchantMenuMixin(MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    /**
     * Both sides build the menu through this constructor (the client passes a ClientSideMerchant), so both
     * add exactly one data slot. The server's slot reads the villager's lock tag; the client's stores the synced value.
     */
    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/trading/Merchant;)V", at = @At("TAIL"))
    private void tradereroll$addLockSlot(int containerId, Inventory inventory, Merchant merchant, CallbackInfo ci) {
        tradereroll$lockSlot = addDataSlot(merchant instanceof Villager villager ? new LockDataSlot(villager) : DataSlot.standalone());
    }

    @Override
    public Merchant tradereroll$trader() {
        return trader;
    }

    @Override
    public MerchantContainer tradereroll$tradeContainer() {
        return tradeContainer;
    }

    @Override
    public boolean tradereroll$locked() {
        return tradereroll$lockSlot.get() != 0;
    }
}
