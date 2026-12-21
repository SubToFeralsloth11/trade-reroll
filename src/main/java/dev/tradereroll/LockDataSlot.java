package dev.tradereroll;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.DataSlot;

/** Server-side menu data slot exposing a villager's lock state (1 = locked) to the client. */
public final class LockDataSlot extends DataSlot {
    private final Villager villager;

    public LockDataSlot(Villager villager) {
        this.villager = villager;
    }

    @Override
    public int get() {
        return TradeReroll.isLocked(villager) ? 1 : 0;
    }

    @Override
    public void set(int value) {}
}
