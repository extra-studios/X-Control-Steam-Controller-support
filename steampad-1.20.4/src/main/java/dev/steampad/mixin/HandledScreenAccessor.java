package dev.steampad.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x")
    int steampad$getX();

    @Accessor("y")
    int steampad$getY();

    @Accessor("focusedSlot")
    Slot steampad$getFocusedSlot();

    @Invoker("onMouseClick")
    void steampad$onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType);
}
