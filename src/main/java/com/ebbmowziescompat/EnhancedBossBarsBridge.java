package com.ebbmowziescompat;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import java.util.Objects;

/**
 * Resolves and invokes Enhanced Boss Bars' {@code BossEventProgress} handler before Mowzie's Mobs
 * draws its custom boss bar.
 *
 * <p>Both Enhanced Boss Bars and Mowzie's Mobs register their {@code BossEventProgress} listeners at
 * {@code EventPriority.HIGHEST}. Enhanced Boss Bars already renders its bars in
 * {@code RenderGuiLayerEvent.Pre} and relies on canceling {@code BossEventProgress} to suppress
 * vanilla/modded boss bars. When Mowzie's Mobs' listener runs first at the same priority, it sees an
 * uncanceled event and renders a second overlapping boss bar.
 *
 * <p>By running Enhanced Boss Bars' own authoritative {@code BossEventProgress} handler first, we
 * honor every Enhanced Boss Bars version (1.1.0–1.1.3+ and legacy 1.0.0) and every config option
 * ({@code enhanced_boss_bars_enabled}, {@code override_all_boss_bars}, per-boss toggles, author
 * selection, renamed bosses) with zero duplicate rendering.
 */
public final class EnhancedBossBarsBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger(EbbMowziesCompatMod.MOD_ID);

    private static final List<HandlerTarget> DEFAULT_TARGETS = List.of(
            // Enhanced Boss Bars 1.1.0 - 1.1.3+ (modId: enhanced_boss_bars)
            new HandlerTarget(
                    "com.nakuring.enhanced_boss_bars.events.NeoForgeClientEvents",
                    "onBossBarRender"
            ),
            // Legacy Enhanced Boss Bars 1.0.0 (modId: enhancedbossbars)
            new HandlerTarget(
                    "com.nakuring.enhancedbossbars.CustomBarRenderer",
                    "onCustomGuiOverlay"
            )
    );

    private static final BossBarHandler NO_OP = event -> {};

    private static volatile BossBarHandler cachedHandler;
    private static volatile Boolean ebbLoaded;
    private static boolean invoking;
    private static boolean loggedInvocationError;

    private EnhancedBossBarsBridge() {
    }

    public static boolean isEnhancedBossBarsLoaded() {
        Boolean loaded = ebbLoaded;
        if (loaded == null) {
            ModList modList = ModList.get();
            loaded = modList != null
                    && (modList.isLoaded("enhanced_boss_bars") || modList.isLoaded("enhancedbossbars"));
            ebbLoaded = loaded;
        }
        return loaded;
    }

    /**
     * Returns {@code true} if Mowzie's Mobs should skip rendering its {@code CustomBossBar} for
     * this event because Enhanced Boss Bars (or another earlier listener) has already handled and
     * canceled it.
     */
    public static boolean shouldSuppressMowziesBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        return shouldSuppressMowziesBossBar(event, getOrResolveHandler());
    }

    static boolean shouldSuppressMowziesBossBar(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            BossBarHandler handler
    ) {
        if (event == null) {
            return false;
        }
        if (event.isCanceled()) {
            return true;
        }
        if (invoking || handler == null) {
            return false;
        }

        invoking = true;
        try {
            handler.handle(event);
        } catch (Throwable throwable) {
            if (!loggedInvocationError) {
                loggedInvocationError = true;
                LOGGER.error(
                        "[{}] Failed while delegating BossEventProgress to Enhanced Boss Bars; allowing Mowzie's Mobs fallback.",
                        EbbMowziesCompatMod.MOD_ID,
                        throwable
                );
            }
            return false;
        } finally {
            invoking = false;
        }

        return event.isCanceled();
    }

    private static BossBarHandler getOrResolveHandler() {
        BossBarHandler handler = cachedHandler;
        if (handler != null) {
            return handler;
        }
        synchronized (EnhancedBossBarsBridge.class) {
            if (cachedHandler == null) {
                cachedHandler = resolveHandler(DEFAULT_TARGETS, EnhancedBossBarsBridge.class.getClassLoader());
            }
            return cachedHandler;
        }
    }

    static BossBarHandler resolveHandler(List<HandlerTarget> targets, ClassLoader classLoader) {
        MethodType expectedType = MethodType.methodType(
                void.class,
                CustomizeGuiOverlayEvent.BossEventProgress.class
        );
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();

        for (HandlerTarget target : targets) {
            try {
                Class<?> clazz = Class.forName(target.className(), false, classLoader);
                MethodHandle handle = lookup.findStatic(clazz, target.methodName(), expectedType);
                LOGGER.info(
                        "[{}] Linked Enhanced Boss Bars handler: {}#{}",
                        EbbMowziesCompatMod.MOD_ID,
                        target.className(),
                        target.methodName()
                );
                return event -> {
                    handle.invokeExact(event);
                };
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException ignored) {
                // Try next known handler target.
            } catch (Throwable throwable) {
                LOGGER.warn(
                        "[{}] Unexpected error probing {}#{}: {}",
                        EbbMowziesCompatMod.MOD_ID,
                        target.className(),
                        target.methodName(),
                        throwable.toString()
                );
            }
        }

        LOGGER.warn(
                "[{}] Could not locate Enhanced Boss Bars BossEventProgress handler; compat bridge is inactive.",
                EbbMowziesCompatMod.MOD_ID
        );
        return NO_OP;
    }

    static void resetForTests() {
        cachedHandler = null;
        invoking = false;
        loggedInvocationError = false;
    }

    @FunctionalInterface
    interface BossBarHandler {
        void handle(CustomizeGuiOverlayEvent.BossEventProgress event) throws Throwable;
    }

    record HandlerTarget(String className, String methodName) {
        HandlerTarget {
            Objects.requireNonNull(className, "className");
            Objects.requireNonNull(methodName, "methodName");
        }
    }
}
