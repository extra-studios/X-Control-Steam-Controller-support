package dev.steampad.mixin;

import dev.steampad.IconButton;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the SteamPad X button to the title and pause screens. */
@Mixin({TitleScreen.class, GameMenuScreen.class})
public abstract class MenuButtonMixin extends Screen {
    private MenuButtonMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void steampad$addButton(CallbackInfo ci) {
        addDrawableChild(new IconButton(this));
    }
}
