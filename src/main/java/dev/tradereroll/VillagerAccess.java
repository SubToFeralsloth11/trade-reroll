package dev.tradereroll;

import net.minecraft.world.entity.player.Player;

/** Added to Villager by VillagerMixin. */
public interface VillagerAccess {
    /** Applies reputation and Hero of the Village discounts to the current offers, as vanilla does when trading starts. */
    void tradereroll$updateSpecialPrices(Player player);
}
