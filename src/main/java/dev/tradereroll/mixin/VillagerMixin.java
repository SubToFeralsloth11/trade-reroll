package dev.tradereroll.mixin;

import dev.tradereroll.TradeReroll;
import dev.tradereroll.VillagerAccess;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Villager.class)
abstract class VillagerMixin implements VillagerAccess {
    @Shadow public abstract VillagerData getVillagerData();

    @Shadow private void updateSpecialPrices(Player player) {}

    @Override
    public void tradereroll$updateSpecialPrices(Player player) {
        updateSpecialPrices(player);
    }

    /**
     * A locked villager keeps its job: vanilla would drop it (and its trades) when the job site block is
     * broken before the first trade. Only a change away from a real profession is blocked, so loading
     * the villager from its save (which starts from no profession) still works.
     */
    @ModifyVariable(method = "setVillagerData", at = @At("HEAD"), argsOnly = true)
    private VillagerData tradereroll$keepLockedProfession(VillagerData next) {
        if (!TradeReroll.isLocked((Villager) (Object) this)) return next;
        VillagerData current = getVillagerData();
        if (current.profession().is(VillagerProfession.NONE) || current.profession().equals(next.profession())) return next;
        return next.withProfession(current.profession());
    }
}
