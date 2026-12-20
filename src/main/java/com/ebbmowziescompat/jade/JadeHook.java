package com.ebbmowziescompat.jade;

import net.neoforged.fml.ModList;

/**
 * Safe entry point for checking Jade state without loading Jade classes when Jade is absent.
 */
public final class JadeHook {
    private static volatile Boolean jadeLoaded;

    private JadeHook() {
    }

    public static boolean isJadeLoaded() {
        Boolean loaded = jadeLoaded;
        if (loaded == null) {
            ModList modList = ModList.get();
            loaded = modList != null && modList.isLoaded("jade");
            jadeLoaded = loaded;
        }
        return loaded;
    }

    public static boolean shouldHideBossBars() {
        return isJadeLoaded() && JadeCompat.shouldHideBossBars();
    }
}
