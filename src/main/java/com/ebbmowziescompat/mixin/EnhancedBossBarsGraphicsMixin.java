package com.ebbmowziescompat.mixin;

import com.ebbmowziescompat.jade.JadeBossBarTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.nakuring.enhanced_boss_bars.implementation.NeoForgeBossBarGraphics", remap = false)
public abstract class EnhancedBossBarsGraphicsMixin {
    @Shadow(remap = false)
    private Font font;

    @Unique
    private String ebbMowziesCompat$lastText;

    @Unique
    private int ebbMowziesCompat$lastTextWidth;

    @Inject(method = "pushScale(FFF)V", at = @At("HEAD"), remap = false)
    private void ebbMowziesCompat$onPushScale(float scale, float centerX, float centerY, CallbackInfo ci) {
        JadeBossBarTracker.pushScale(scale, centerX, centerY);
    }

    @Inject(method = "popScale()V", at = @At("HEAD"), remap = false)
    private void ebbMowziesCompat$onPopScale(CallbackInfo ci) {
        JadeBossBarTracker.popScale();
    }

    @Inject(
            method = "drawTexture(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V",
            at = @At("HEAD"),
            remap = false
    )
    private void ebbMowziesCompat$onDrawTexture(
            ResourceLocation texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height,
            int textureWidth,
            int textureHeight,
            CallbackInfo ci
    ) {
        if (texture != null && JadeBossBarTracker.isTrackingEnhancedBossBars()) {
            JadeBossBarTracker.recordDrawRect(x, y, width, height);
        }
    }

    @Inject(
            method = "drawText(Ljava/lang/String;IIIZ)V",
            at = @At("HEAD"),
            remap = false
    )
    private void ebbMowziesCompat$onDrawText(
            String text,
            int x,
            int y,
            int color,
            boolean shadow,
            CallbackInfo ci
    ) {
        if (!JadeBossBarTracker.isTrackingEnhancedBossBars() || text == null || text.isEmpty() || this.font == null) {
            return;
        }
        int width;
        if (text == this.ebbMowziesCompat$lastText || text.equals(this.ebbMowziesCompat$lastText)) {
            width = this.ebbMowziesCompat$lastTextWidth;
        } else {
            width = this.font.width(text);
            this.ebbMowziesCompat$lastText = text;
            this.ebbMowziesCompat$lastTextWidth = width;
        }
        JadeBossBarTracker.recordDrawRect(x, y, width, this.font.lineHeight);
    }
}
