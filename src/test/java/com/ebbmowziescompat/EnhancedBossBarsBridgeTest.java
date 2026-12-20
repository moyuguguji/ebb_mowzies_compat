package com.ebbmowziescompat;

import com.ebbmowziescompat.mixin.EbbMowziesCompatMixinPlugin;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnhancedBossBarsBridgeTest {
    @BeforeEach
    void setUp() {
        EnhancedBossBarsBridge.resetForTests();
        FakeEbbHandler.calls.set(0);
        FakeEbbHandler.shouldCancel = false;
    }

    private static CustomizeGuiOverlayEvent.BossEventProgress newEvent() {
        return new CustomizeGuiOverlayEvent.BossEventProgress(null, null, null, null, 0, 12, 19);
    }

    @Test
    void suppressesMowziesWhenEbbCancelsEvent() {
        CustomizeGuiOverlayEvent.BossEventProgress event = newEvent();
        AtomicInteger calls = new AtomicInteger();

        boolean suppressed = EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event, e -> {
            calls.incrementAndGet();
            e.setCanceled(true);
        });

        assertTrue(suppressed);
        assertTrue(event.isCanceled());
        assertEquals(1, calls.get());
    }

    @Test
    void allowsMowziesWhenEbbLeavesEventUncanceled() {
        CustomizeGuiOverlayEvent.BossEventProgress event = newEvent();
        AtomicInteger calls = new AtomicInteger();

        boolean suppressed = EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event, e -> calls.incrementAndGet());

        assertFalse(suppressed);
        assertFalse(event.isCanceled());
        assertEquals(1, calls.get());
    }

    @Test
    void suppressesImmediatelyWhenEventAlreadyCanceledWithoutCallingEbb() {
        CustomizeGuiOverlayEvent.BossEventProgress event = newEvent();
        event.setCanceled(true);
        AtomicInteger calls = new AtomicInteger();

        boolean suppressed = EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event, e -> calls.incrementAndGet());

        assertTrue(suppressed);
        assertEquals(0, calls.get());
    }

    @Test
    void failsOpenSafelyWhenEbbHandlerThrows() {
        CustomizeGuiOverlayEvent.BossEventProgress event = newEvent();

        boolean suppressed = EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event, e -> {
            throw new IllegalStateException("simulated EBB error");
        });

        assertFalse(suppressed);
        assertFalse(event.isCanceled());
    }

    @Test
    void resolvesAndInvokesStaticMethodHandle() {
        EnhancedBossBarsBridge.BossBarHandler handler = EnhancedBossBarsBridge.resolveHandler(
                List.of(
                        new EnhancedBossBarsBridge.HandlerTarget("com.example.NonExistent", "missing"),
                        new EnhancedBossBarsBridge.HandlerTarget(FakeEbbHandler.class.getName(), "onBossBarRender")
                ),
                FakeEbbHandler.class.getClassLoader()
        );

        FakeEbbHandler.shouldCancel = true;
        CustomizeGuiOverlayEvent.BossEventProgress canceledEvent = newEvent();
        assertTrue(EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(canceledEvent, handler));
        assertTrue(canceledEvent.isCanceled());

        FakeEbbHandler.shouldCancel = false;
        CustomizeGuiOverlayEvent.BossEventProgress passedEvent = newEvent();
        assertFalse(EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(passedEvent, handler));
        assertFalse(passedEvent.isCanceled());

        assertEquals(2, FakeEbbHandler.calls.get());
    }

    @Test
    void returnsNoOpWhenNoTargetExists() {
        EnhancedBossBarsBridge.BossBarHandler handler = EnhancedBossBarsBridge.resolveHandler(
                List.of(new EnhancedBossBarsBridge.HandlerTarget("com.example.NonExistent", "missing")),
                EnhancedBossBarsBridgeTest.class.getClassLoader()
        );

        CustomizeGuiOverlayEvent.BossEventProgress event = newEvent();
        assertFalse(EnhancedBossBarsBridge.shouldSuppressMowziesBossBar(event, handler));
        assertFalse(event.isCanceled());
    }

    @Test
    void mixinPluginOnlyAppliesWhenRequiredModsArePresent() {
        String mowziesMixin = "com.ebbmowziescompat.mixin.MowziesBossBarMixin";
        String ebbEventsMixin = "com.ebbmowziescompat.mixin.EnhancedBossBarsEventsMixin";
        String ebbGraphicsMixin = "com.ebbmowziescompat.mixin.EnhancedBossBarsGraphicsMixin";
        String jadeClientMixin = "com.ebbmowziescompat.mixin.JadeClientProxyMixin";
        String jadeBoxMixin = "com.ebbmowziescompat.mixin.JadeBoxElementMixin";

        // MowziesBossBarMixin: needs mowziesmobs + (any EBB or Jade)
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(mowziesMixin, true, true, false, false));
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(mowziesMixin, true, false, true, false));
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(mowziesMixin, true, false, false, true));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(mowziesMixin, true, false, false, false));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(mowziesMixin, false, true, false, true));

        // EBB mixins: need enhanced_boss_bars (1.1.x) + jade
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(ebbEventsMixin, false, true, false, true));
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(ebbGraphicsMixin, false, true, false, true));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(ebbEventsMixin, true, true, false, false));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(ebbGraphicsMixin, true, false, true, true));

        // Jade mixins: need jade + any EBB
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(jadeClientMixin, false, true, false, true));
        assertTrue(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(jadeBoxMixin, false, false, true, true));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(jadeClientMixin, true, false, false, true));
        assertFalse(EbbMowziesCompatMixinPlugin.shouldApplyMixinForMods(jadeBoxMixin, true, true, false, false));
    }

    public static final class FakeEbbHandler {
        static final AtomicInteger calls = new AtomicInteger();
        static boolean shouldCancel;

        public static void onBossBarRender(CustomizeGuiOverlayEvent.BossEventProgress event) {
            calls.incrementAndGet();
            if (shouldCancel) {
                event.setCanceled(true);
            }
        }
    }
}
