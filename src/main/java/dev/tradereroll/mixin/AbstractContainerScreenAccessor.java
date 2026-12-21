package dev.tradereroll.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int tradereroll$leftPos();

    @Accessor("topPos")
    int tradereroll$topPos();

    @Accessor("imageWidth")
    int tradereroll$imageWidth();
}
