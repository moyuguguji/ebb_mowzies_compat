package com.ebbmowziescompat.jade;

import snownee.jade.api.config.IWailaConfig;
import snownee.jade.overlay.OverlayRenderer;

/**
 * Direct Jade API bridge. Only loaded when Jade is installed.
 */
public final class JadeCompat {
    private JadeCompat() {
    }

    public static boolean shouldHideBossBars() {
        IWailaConfig.BossBarOverlapMode mode = IWailaConfig.get().getGeneral().getBossBarOverlapMode();
        return mode == IWailaConfig.BossBarOverlapMode.HIDE_BOSS_BAR && OverlayRenderer.shown;
    }

    public static boolean isHideTooltipMode() {
        return IWailaConfig.get().getGeneral().getBossBarOverlapMode() == IWailaConfig.BossBarOverlapMode.HIDE_TOOLTIP;
    }

    public static boolean isPushDownOrHideTooltipMode() {
        IWailaConfig.BossBarOverlapMode mode = IWailaConfig.get().getGeneral().getBossBarOverlapMode();
        return mode == IWailaConfig.BossBarOverlapMode.PUSH_DOWN
                || mode == IWailaConfig.BossBarOverlapMode.HIDE_TOOLTIP;
    }
}
