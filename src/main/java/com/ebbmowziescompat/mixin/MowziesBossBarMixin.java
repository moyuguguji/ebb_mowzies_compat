package com.ebbmowziescompat.mixin;

import com.ebbmowziescompat.EnhancedBossBarsBridge;
import com.ebbmowziescompat.jade.JadeHook;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.bobmowzie.mowziesmobs.client.ClientEventHandler", remap = false)
public abstract class MowziesBossBarMixin {
    @Inject(
            method = "onRenderBossBar(Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void ebbMowziesCompat$deferToEnhancedBossBars(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            CallbackInfo ci
    ) {
        if (JadeHook.shouldHideBossBars()) {
            event.setCanceled(true);
            ci.cancel();
            return;
        }
        if (EnhancedBossBarsBridge.isEnhancedBossBarsLoaded()
                && EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event)) {
            ci.cancel();
        }
    }
}
