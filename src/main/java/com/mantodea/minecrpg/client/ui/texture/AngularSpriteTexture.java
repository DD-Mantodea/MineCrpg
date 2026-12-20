package com.mantodea.minecrpg.client.ui.texture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.texture.TransformTexture;
import com.lowdragmc.lowdraglib2.math.Position;
import com.lowdragmc.lowdraglib2.math.Size;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;

/**
 * LDLib2 texture that reveals a sprite by an angular progress mask. Pixel
 * drawing is performed by LDLib2 SpriteTextures; callers only supply progress.
 */
public final class AngularSpriteTexture extends TransformTexture {
    public enum AngleOrigin {
        SIX_O_CLOCK,
        TWELVE_O_CLOCK
    }

    public enum MaskMode {
        LEADING,
        TRAILING
    }

    private final ResourceLocation image;

    private final int size;

    private final AngleOrigin origin;

    private final MaskMode mode;

    private final DoubleSupplier progress;

    private final List<MaskedPixel> pixels = new ArrayList<>();

    private boolean loaded;

    public AngularSpriteTexture(
        ResourceLocation image,
        int size,
        AngleOrigin origin,
        MaskMode mode,
        DoubleSupplier progress
    ) {
        this.image = image;
        this.size = size;
        this.origin = origin;
        this.mode = mode;
        this.progress = progress;
    }

    @Override
    public AngularSpriteTexture copy() {
        return new AngularSpriteTexture(image, size, origin, mode, progress);
    }

    @Override
    protected void drawInternal(
        GuiGraphics graphics,
        float mouseX,
        float mouseY,
        float x,
        float y,
        float width,
        float height,
        float partialTicks
    ) {
        loadPixels();

        if (pixels.isEmpty())
            return;

        var value = Math.max(0.0, Math.min(1.0, progress.getAsDouble()));

        for (var pixel : pixels) {
            var visible = mode == MaskMode.LEADING
                ? pixel.angleFraction() <= value
                : pixel.angleFraction() >= value;

            if (!visible)
                continue;

            pixel.sprite().draw(
                graphics,
                mouseX,
                mouseY,
                x + pixel.x(),
                y + pixel.y(),
                1.0F,
                1.0F,
                partialTicks
            );
        }
    }

    private void loadPixels() {
        if (loaded)
            return;

        loaded = true;

        try {
            var resource = Minecraft.getInstance().getResourceManager().getResource(image);

            if (resource.isEmpty())
                return;

            try (var input = resource.get().open(); var nativeImage = NativeImage.read(input)) {
                var center = (nativeImage.getWidth() - 1) / 2.0;

                for (var y = 0; y < Math.min(size, nativeImage.getHeight()); y++) {
                    for (var x = 0; x < Math.min(size, nativeImage.getWidth()); x++) {
                        if ((nativeImage.getPixelRGBA(x, y) >>> 24) == 0)
                            continue;

                        var dx = x - center;
                        var dy = y - center;
                        double angle;

                        if (origin == AngleOrigin.SIX_O_CLOCK)
                            angle = Math.atan2(dy, dx) - Math.PI / 2.0;
                        else
                            angle = Math.atan2(dx, -dy);

                        if (angle < 0.0)
                            angle += Math.PI * 2.0;

                        var sprite = SpriteTexture.of(image)
                            .setSpritePosition(Position.of(x, y))
                            .setSpriteSize(Size.of(1, 1));
                        pixels.add(new MaskedPixel(x, y, angle / (Math.PI * 2.0), sprite));
                    }
                }
            }
        } catch (Exception exception) {
            loaded = false;
        }
    }

    private record MaskedPixel(int x, int y, double angleFraction, SpriteTexture sprite) {}
}
