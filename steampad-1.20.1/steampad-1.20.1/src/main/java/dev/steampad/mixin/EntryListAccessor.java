package dev.steampad.mixin;

import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntryListWidget.class)
public interface EntryListAccessor {
    @Invoker("getRowTop")
    int steampad$getRowTop(int index);

    @Accessor("itemHeight")
    int steampad$getItemHeight();
}
