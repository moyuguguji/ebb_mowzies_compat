package com.ebbmowziescompat.mixin;

import com.ebbmowziescompat.jade.JadeBossBarTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.ui.TooltipRect;
import snownee.jade.impl.ui.BoxElement;
import snownee.jade.util.ClientProxy;

@Mixin(value = BoxElement.class, remap = false)
public abstract class JadeBoxElementMixin {
    @Unique
    private boolean ebbMowziesCompat$deferPushDown;

    @Redirect(
            method = "updateExpectedRect(Lsnownee/jade/api/ui/TooltipRect;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lsnownee/jade/util/ClientProxy;getBossBarRect()Lnet/minecraft/client/renderer/Rect2i;"
            ),
            remap = false
    )
    private Rect2i ebbMowziesCompat$suppressVanillaBossBarPushDown() {
        if (JadeBossBarTracker.hasEnhancedBossBars()) {
            this.ebbMowziesCompat$deferPushDown = true;
            return null;
        }
        this.ebbMowziesCompat$deferPushDown = false;
        return ClientProxy.getBossBarRect();
    }

    @Inject(
            method = "updateExpectedRect(Lsnownee/jade/api/ui/TooltipRect;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void ebbMowziesCompat$applyEnhancedBossBarPushDown(TooltipRect rect, CallbackInfo ci) {
        if (this.ebbMowziesCompat$deferPushDown) {
            this.ebbMowziesCompat$deferPushDown = false;
            int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            JadeBossBarTracker.pushDownTooltipIfOverlapping(rect.expectedRect, screenHeight);
        }
    }
}
