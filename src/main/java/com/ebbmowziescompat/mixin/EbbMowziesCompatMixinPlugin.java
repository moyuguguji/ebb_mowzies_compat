package com.ebbmowziescompat.mixin;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class EbbMowziesCompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        LoadingModList modList = FMLLoader.getLoadingModList();
        if (modList == null) {
            return false;
        }
        return shouldApplyMixinForMods(
                mixinClassName,
                modList.getModFileById("mowziesmobs") != null,
                modList.getModFileById("enhanced_boss_bars") != null,
                modList.getModFileById("enhancedbossbars") != null,
                modList.getModFileById("jade") != null
        );
    }

    public static boolean shouldApplyMixinForMods(
            String mixinClassName,
            boolean hasMowziesMobs,
            boolean hasEnhancedBossBars,
            boolean hasLegacyEnhancedBossBars,
            boolean hasJade
    ) {
        boolean hasAnyEbb = hasEnhancedBossBars || hasLegacyEnhancedBossBars;
        if (mixinClassName.endsWith("MowziesBossBarMixin")) {
            return hasMowziesMobs && (hasAnyEbb || hasJade);
        }
        if (mixinClassName.endsWith("EnhancedBossBarsEventsMixin")
                || mixinClassName.endsWith("EnhancedBossBarsGraphicsMixin")) {
            return hasEnhancedBossBars && hasJade;
        }
        if (mixinClassName.endsWith("JadeClientProxyMixin")
                || mixinClassName.endsWith("JadeBoxElementMixin")) {
            return hasJade && hasAnyEbb;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
