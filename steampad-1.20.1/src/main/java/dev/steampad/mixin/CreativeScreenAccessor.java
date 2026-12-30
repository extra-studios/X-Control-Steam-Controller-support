package dev.steampad.mixin;

import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.item.ItemGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreativeInventoryScreen.class)
public interface CreativeScreenAccessor {
    @Accessor("selectedTab")
    static ItemGroup steampad$getSelectedTab() {
        throw new AssertionError();
    }

    @Invoker("setSelectedTab")
    void steampad$setSelectedTab(ItemGroup group);
}
