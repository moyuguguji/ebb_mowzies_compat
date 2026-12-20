package com.ebbmowziescompat.mixin;

import com.ebbmowziescompat.jade.JadeBossBarTracker;
import com.ebbmowziescompat.jade.JadeCompat;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.nakuring.enhanced_boss_bars.events.NeoForgeClientEvents", remap = false)
public abstract class EnhancedBossBarsEventsMixin {
    @Inject(
            method = "onBossOverlayLayerRender(Lnet/neoforged/neoforge/client/event/RenderGuiLayerEvent$Pre;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void ebbMowziesCompat$beforeEnhancedBossBarLayer(
            RenderGuiLayerEvent.Pre event,
            CallbackInfo ci
    ) {
        if (event.getName() != VanillaGuiLayers.BOSS_OVERLAY && !event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            return;
        }
        JadeBossBarTracker.beginEnhancedBossBarsFrame();
        if (JadeCompat.shouldHideBossBars()) {
            JadeBossBarTracker.endEnhancedBossBarsFrame();
            ci.cancel();
        }
    }

    @Inject(
            method = "onBossOverlayLayerRender(Lnet/neoforged/neoforge/client/event/RenderGuiLayerEvent$Pre;)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void ebbMowziesCompat$afterEnhancedBossBarLayer(
            RenderGuiLayerEvent.Pre event,
            CallbackInfo ci
    ) {
        if (event.getName() == VanillaGuiLayers.BOSS_OVERLAY || event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            JadeBossBarTracker.endEnhancedBossBarsFrame();
        }
    }

    @Inject(
            method = "onBossBarRender(Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;)V",
            at = @At("HEAD"),
            remap = false
    )
    private static void ebbMowziesCompat$beforeEbbCancelCheck(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            CallbackInfo ci
    ) {
        JadeBossBarTracker.beginEbbBossEventCheck(event, event.isCanceled());
    }

    @Inject(
            method = "onBossBarRender(Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void ebbMowziesCompat$afterEbbCancelCheck(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            CallbackInfo ci
    ) {
        JadeBossBarTracker.endEbbBossEventCheck(event, event.isCanceled());
    }
}
