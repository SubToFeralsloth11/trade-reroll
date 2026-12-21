package dev.tradereroll.mixin;

import dev.tradereroll.TradeReroll;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MerchantMenu has no button handler of its own, so the vanilla menu-button packet carries Reroll and Lock clicks. */
@Mixin(AbstractContainerMenu.class)
abstract class AbstractContainerMenuMixin {
    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void tradereroll$handleButtons(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof MerchantMenu menu) || !(player instanceof ServerPlayer serverPlayer)) return;
        if (buttonId == TradeReroll.REROLL_BUTTON) cir.setReturnValue(TradeReroll.reroll(menu, serverPlayer));
        else if (buttonId == TradeReroll.LOCK_BUTTON) cir.setReturnValue(TradeReroll.toggleLock(menu));
    }
}
