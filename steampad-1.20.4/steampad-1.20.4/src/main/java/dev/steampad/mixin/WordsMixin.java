package dev.steampad.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.client.resource.language.TranslationStorage;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Livelier wording for the world and server loading screens. Only replaces the English text. */
@Mixin(TranslationStorage.class)
public class WordsMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private void steampad$words(String key, String fallback, CallbackInfoReturnable<String> cir) {
        String[] swap = switch (key) {
            case "menu.loadingLevel" -> new String[]{"Loading world", "Opening your world"};
            case "menu.generatingLevel" -> new String[]{"Generating world", "Dreaming up a new world"};
            case "menu.generatingTerrain" -> new String[]{"Building terrain", "Raising the mountains"};
            case "multiplayer.downloadingTerrain" -> new String[]{"Loading terrain...", "Your adventure is nearly ready..."};
            case "menu.preparingSpawn" -> new String[]{"Preparing spawn area: %s%%", "Setting up your first steps: %s%%"};
            case "menu.savingLevel" -> new String[]{"Saving world", "Keeping your progress safe"};
            case "connect.connecting" -> new String[]{"Connecting to the server...", "Heading to the server..."};
            case "connect.joining" -> new String[]{"Joining world...", "Stepping through the portal..."};
            default -> null;
        };
        if (swap != null && swap[0].equals(cir.getReturnValue())) cir.setReturnValue(swap[1]);
    }
}
