package com.ebbmowziescompat.mixin;

import com.ebbmowziescompat.jade.JadeBossBarTracker;
import com.ebbmowziescompat.jade.JadeCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.util.ClientProxy;

@Mixin(value = ClientProxy.class, remap = false)
public abstract class JadeClientProxyMixin {
    @Inject(
            method = "drawBossBarPost(Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void ebbMowziesCompat$filterEnhancedBossBarsPost(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            CallbackInfo ci
    ) {
        if (JadeBossBarTracker.consumeCanceledByEnhancedBossBars(event) || JadeCompat.shouldHideBossBars()) {
            ci.cancel();
            return;
        }
        if (JadeCompat.isPushDownOrHideTooltipMode()) {
            int guiWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int left = guiWidth / 2 - 91;
            int top = Math.max(0, event.getY() - 9);
            int bottom = Math.max(event.getY() + 5, event.getY() + event.getIncrement() - 12);
            JadeBossBarTracker.recordOtherBossBar(left, top, 182, Math.max(1, bottom - top));
        }
    }

    @Inject(
            method = "getBossBarRect()Lnet/minecraft/client/renderer/Rect2i;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void ebbMowziesCompat$provideEnhancedBossBarRect(CallbackInfoReturnable<Rect2i> cir) {
        Rect2i combined = JadeBossBarTracker.getCombinedBossBarRect();
        if (JadeBossBarTracker.hasEnhancedBossBars()) {
            cir.setReturnValue(combined);
        } else if (combined != null && JadeCompat.isHideTooltipMode()) {
            cir.setReturnValue(combined);
        }
    }

    @Inject(
            method = "onRenderTick(Lnet/minecraft/client/gui/GuiGraphics;F)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void ebbMowziesCompat$resetBossBarTracker(GuiGraphics guiGraphics, float tickDelta, CallbackInfo ci) {
        JadeBossBarTracker.endFrame();
    }
}
