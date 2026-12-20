package com.ebbmowziescompat;

import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EbbMowziesCompatMod.MOD_ID)
public final class EbbMowziesCompatMod {
    public static final String MOD_ID = "ebb_mowzies_compat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public EbbMowziesCompatMod() {
        ModList modList = ModList.get();
        boolean hasMowzies = modList != null && modList.isLoaded("mowziesmobs");
        boolean hasEbb = modList != null
                && (modList.isLoaded("enhanced_boss_bars") || modList.isLoaded("enhancedbossbars"));
        boolean hasJade = modList != null && modList.isLoaded("jade");
        LOGGER.info(
                "[{}] Loaded compat hooks (mowziesmobs={}, enhanced_boss_bars={}, jade={}).",
                MOD_ID,
                hasMowzies,
                hasEbb,
                hasJade
        );
    }
}
