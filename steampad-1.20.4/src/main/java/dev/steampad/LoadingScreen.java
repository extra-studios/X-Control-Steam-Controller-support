package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Shown between the normal loading screen and the title screen: SteamPad X and the controller side by side. Mod resources are not
 * ready this early, so our pictures are read straight from the jar.
 */
public final class LoadingScreen {
    private static final Map<String, Identifier> TEXTURES = new HashMap<>();

    /**
     * alpha fades the black background; logos is how visible the artwork on it is. The artwork is only
     * shown while the background is solid, so everything on it fades as one.
     */
    public static void render(DrawContext ctx, float alpha, float logos) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        float s = Math.min(w * 0.7f / 1184, h * 0.6f / 370); // screen units per pixel of the design

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 100);
        fill(ctx, 0, 0, w, h, 0x0E0E0E, alpha);
        if (logos <= 0f) {
            ctx.draw();
            ctx.getMatrices().pop();
            return;
        }
        ctx.getMatrices().push();
        ctx.getMatrices().translate(w / 2f, h / 2f, 0);
        ctx.getMatrices().scale(s, s, 1);
        // From here on, units are design pixels measured from the middle of the screen.
        fill(ctx, 1, -167, 10, 160, 0xE6E6E6, 1f);
        ctx.draw();

        RenderSystem.enableBlend();
        picture(ctx, "brand", -592, -185, 552, 360, 331, 216);
        picture(ctx, "pad", 82, -171, 510, 328, 306, 197);
        ctx.getMatrices().pop();

        ctx.getMatrices().translate(0, 0, 10);
        fill(ctx, 0, 0, w, h, 0x0E0E0E, 1f - logos);
        ctx.draw();
        ctx.getMatrices().pop();
    }

    /** The thin bar used on the normal loading screen in place of the boxed one. */
    public static void bar(DrawContext ctx, int left, int right, int middle, float progress, float opacity) {
        fill(ctx, left, middle - 1, right, middle + 1, 0xFF8A90, opacity);
        fill(ctx, left, middle - 1, left + Math.round((right - left) * progress), middle + 1, 0xFFFFFF, opacity);
    }

    private static void fill(DrawContext ctx, int x1, int y1, int x2, int y2, int rgb, float alpha) {
        ctx.fill(RenderLayer.getGuiOverlay(), x1, y1, x2, y2, (int) (alpha * 255) << 24 | rgb);
    }

    private static void picture(DrawContext ctx, String name, int x, int y, int w, int h, int tw, int th) {
        Identifier id = TEXTURES.computeIfAbsent(name, LoadingScreen::load);
        if (id != null) ctx.drawTexture(id, x, y, w, h, 0, 0, tw, th, tw, th);
    }

    private static Identifier load(String name) {
        try (InputStream in = LoadingScreen.class.getResourceAsStream(
                "/assets/steampad/textures/gui/loading/" + name + ".png")) {
            Identifier id = new Identifier("steampad", "loading/" + name);
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(id, new NativeImageBackedTexture(NativeImage.read(in)));
            return id;
        } catch (Exception e) {
            System.err.println("[SteamPad X] Loading screen picture failed: " + name + " " + e);
            return null;
        }
    }
}
