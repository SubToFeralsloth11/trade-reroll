package dev.tradereroll;

import dev.tradereroll.mixin.AbstractVillagerInvoker;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;

public final class TradeReroll {
    /** Menu button ids sent through the vanilla container-button packet; merchant menus use none. */
    public static final int REROLL_BUTTON = 0x7252_0001;
    public static final int LOCK_BUTTON = 0x7252_0002;
    /** Entity tag marking a locked villager; saved with the villager. */
    public static final String LOCK_TAG = "tradereroll_locked";
    /** Rerolls that come out with fewer trades (duplicates dropped) are retried so the trade list never shrinks. */
    private static final int MAX_ATTEMPTS = 16;

    private TradeReroll() {}

    public static boolean isLocked(Villager villager) {
        return villager.entityTags().contains(LOCK_TAG);
    }

    /** Server side: replaces every trade the villager has unlocked so far with freshly rolled ones. */
    public static boolean reroll(MerchantMenu menu, ServerPlayer player) {
        if (!(((TradeMenuAccess) menu).tradereroll$trader() instanceof Villager villager)) return false;
        ServerLevel level = (ServerLevel) villager.level();
        if (isLocked(villager)) {
            sound(level, villager, SoundEvents.VILLAGER_NO);
            return false;
        }
        VillagerData data = villager.getVillagerData();
        VillagerProfession profession = data.profession().value();
        int oldSize = villager.getOffers().size();

        MerchantOffers fresh = null;
        for (int attempt = 0; attempt < MAX_ATTEMPTS && fresh == null; attempt++) {
            MerchantOffers candidate = new MerchantOffers();
            for (int tier = 1; tier <= data.level(); tier++) {
                ResourceKey<TradeSet> trades = profession.getTrades(tier);
                if (trades != null) ((AbstractVillagerInvoker) villager).tradereroll$addOffersFromTradeSet(level, candidate, trades);
            }
            if (!candidate.isEmpty() && candidate.size() >= oldSize) fresh = candidate;
        }
        if (fresh == null) {
            sound(level, villager, SoundEvents.VILLAGER_NO);
            return false;
        }

        villager.setOffers(fresh);
        ((VillagerAccess) villager).tradereroll$updateSpecialPrices(player);
        ((TradeMenuAccess) menu).tradereroll$tradeContainer().updateSellItem();
        player.sendMerchantOffers(menu.containerId, fresh, data.level(), villager.getVillagerXp(),
                villager.showProgressBar(), villager.canRestock());
        sound(level, villager, SoundEvents.VILLAGER_YES);
        return true;
    }

    /** Server side: toggles the lock tag. */
    public static boolean toggleLock(MerchantMenu menu) {
        if (!(((TradeMenuAccess) menu).tradereroll$trader() instanceof Villager villager)) return false;
        boolean locked = isLocked(villager) ? !villager.removeTag(LOCK_TAG) : villager.addTag(LOCK_TAG);
        sound((ServerLevel) villager.level(), villager, locked ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO);
        return true;
    }

    private static void sound(ServerLevel level, Villager villager, SoundEvent sound) {
        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }
}
