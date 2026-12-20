package com.ebbmowziescompat;

import com.ebbmowziescompat.jade.JadeBossBarTracker;
import net.minecraft.client.renderer.Rect2i;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JadeBossBarTrackerTest {
    @BeforeEach
    void setUp() {
        JadeBossBarTracker.endFrame();
    }

    @Test
    void computesScaledScreenSpaceBoundsAccurately() {
        JadeBossBarTracker.beginEnhancedBossBarsFrame();
        // Simulate guiScaledWidth = 480, anchorX = 240, anchorY = 2, effectiveScale = 0.75
        JadeBossBarTracker.pushScale(0.75F, 240.0F, 2.0F);
        // Simulate 200x60 overlay centered at x = 240 => local [140..340] x [2..62]
        JadeBossBarTracker.recordDrawRect(140, 2, 200, 60);
        JadeBossBarTracker.popScale();
        JadeBossBarTracker.endEnhancedBossBarsFrame();

        assertTrue(JadeBossBarTracker.hasEnhancedBossBars());
        Rect2i rect = JadeBossBarTracker.getEnhancedBossBarsRect();
        assertNotNull(rect);
        // x: 240 +/- 100*0.75 = [165..315], y: 2 + [0..60]*0.75 = [2..47]
        assertEquals(165, rect.getX());
        assertEquals(2, rect.getY());
        assertEquals(150, rect.getWidth());
        assertEquals(45, rect.getHeight());
    }

    @Test
    void ignoresDrawCallsOutsideActiveEnhancedBossBarsFrame() {
        // Preview rendering in config screen must not affect Jade tracking
        JadeBossBarTracker.pushScale(0.5F, 100.0F, 10.0F);
        JadeBossBarTracker.recordDrawRect(50, 10, 200, 70);
        JadeBossBarTracker.popScale();

        assertFalse(JadeBossBarTracker.hasEnhancedBossBars());
        assertNull(JadeBossBarTracker.getCombinedBossBarRect());
    }

    @Test
    void pushesTooltipBelowTallEnhancedBossBar() {
        Rect2i ebbRect = new Rect2i(167, 2, 146, 54); // bottom = 56
        Rect2i tooltip = new Rect2i(180, 4, 120, 34);

        JadeBossBarTracker.pushDownTooltipIfOverlapping(tooltip, ebbRect, null, 270);

        assertEquals(56 + JadeBossBarTracker.TOOLTIP_PADDING, tooltip.getY());
    }

    @Test
    void doesNotPushTooltipWhenBossBarIsElsewhereOnScreen() {
        // Boss bar on top-left; Jade at top-center
        Rect2i topLeftBar = new Rect2i(0, 2, 146, 54);
        Rect2i tooltip = new Rect2i(180, 4, 120, 34);
        JadeBossBarTracker.pushDownTooltipIfOverlapping(tooltip, topLeftBar, null, 270);
        assertEquals(4, tooltip.getY());

        // Boss bar at bottom-center; Jade at top-center
        Rect2i bottomBar = new Rect2i(167, 210, 146, 54);
        JadeBossBarTracker.pushDownTooltipIfOverlapping(tooltip, bottomBar, null, 270);
        assertEquals(4, tooltip.getY());
    }

    @Test
    void pushesTooltipAboveWhenBothBossBarAndTooltipAreAtBottom() {
        Rect2i bottomBar = new Rect2i(167, 210, 146, 54); // [210..264]
        Rect2i tooltip = new Rect2i(180, 226, 120, 34);   // overlaps bottom bar

        JadeBossBarTracker.pushDownTooltipIfOverlapping(tooltip, bottomBar, null, 270);

        assertEquals(210 - 34 - JadeBossBarTracker.TOOLTIP_PADDING, tooltip.getY());
    }

    @Test
    void avoidsOverlappingBothEnhancedAndVanillaBossBars() {
        Rect2i ebbRect = new Rect2i(167, 2, 146, 54);      // [2..56]
        Rect2i vanillaRect = new Rect2i(149, 60, 182, 20); // [60..80]
        Rect2i tooltip = new Rect2i(180, 4, 120, 34);

        // Pass 1 pushes below ebbRect to y=60, which hits vanillaRect [60..80]; pass 2 pushes to y=84
        JadeBossBarTracker.pushDownTooltipIfOverlapping(tooltip, ebbRect, vanillaRect, 270);

        assertEquals(80 + JadeBossBarTracker.TOOLTIP_PADDING, tooltip.getY());
    }

    @Test
    void tracksEventsCanceledByEnhancedBossBarsOnly() {
        Object ebbCanceled = new Object();
        JadeBossBarTracker.beginEbbBossEventCheck(ebbCanceled, false);
        JadeBossBarTracker.endEbbBossEventCheck(ebbCanceled, true);
        assertTrue(JadeBossBarTracker.consumeCanceledByEnhancedBossBars(ebbCanceled));
        assertFalse(JadeBossBarTracker.consumeCanceledByEnhancedBossBars(ebbCanceled));

        Object alreadyCanceled = new Object();
        JadeBossBarTracker.beginEbbBossEventCheck(alreadyCanceled, true);
        JadeBossBarTracker.endEbbBossEventCheck(alreadyCanceled, true);
        assertFalse(JadeBossBarTracker.consumeCanceledByEnhancedBossBars(alreadyCanceled));

        Object notCanceled = new Object();
        JadeBossBarTracker.beginEbbBossEventCheck(notCanceled, false);
        JadeBossBarTracker.endEbbBossEventCheck(notCanceled, false);
        assertFalse(JadeBossBarTracker.consumeCanceledByEnhancedBossBars(notCanceled));
    }

    @Test
    void endFrameClearsAllTrackedRects() {
        JadeBossBarTracker.beginEnhancedBossBarsFrame();
        JadeBossBarTracker.recordDrawRect(100, 4, 180, 50);
        JadeBossBarTracker.endEnhancedBossBarsFrame();
        JadeBossBarTracker.recordOtherBossBar(120, 60, 182, 19);

        Rect2i combined = JadeBossBarTracker.getCombinedBossBarRect();
        assertNotNull(combined);
        assertEquals(100, combined.getX());
        assertEquals(4, combined.getY());
        assertEquals(202, combined.getWidth());
        assertEquals(75, combined.getHeight());

        JadeBossBarTracker.endFrame();
        assertFalse(JadeBossBarTracker.hasEnhancedBossBars());
        assertNull(JadeBossBarTracker.getEnhancedBossBarsRect());
        assertNull(JadeBossBarTracker.getOtherBossBarsRect());
        assertNull(JadeBossBarTracker.getCombinedBossBarRect());
    }

    @Test
    void reusesRectInstancesAcrossFramesWithoutStaleBounds() {
        JadeBossBarTracker.beginEnhancedBossBarsFrame();
        JadeBossBarTracker.recordDrawRect(10, 2, 100, 40);
        JadeBossBarTracker.endEnhancedBossBarsFrame();
        Rect2i frame1Ebb = JadeBossBarTracker.getEnhancedBossBarsRect();
        JadeBossBarTracker.recordOtherBossBar(50, 50, 182, 19);
        JadeBossBarTracker.recordOtherBossBar(50, 69, 182, 19);
        Rect2i frame1Other = JadeBossBarTracker.getOtherBossBarsRect();
        assertNotNull(frame1Ebb);
        assertNotNull(frame1Other);
        assertEquals(38, frame1Other.getHeight());
        JadeBossBarTracker.endFrame();

        JadeBossBarTracker.beginEnhancedBossBarsFrame();
        JadeBossBarTracker.recordDrawRect(200, 10, 80, 30);
        JadeBossBarTracker.endEnhancedBossBarsFrame();
        Rect2i frame2Ebb = JadeBossBarTracker.getEnhancedBossBarsRect();
        JadeBossBarTracker.recordOtherBossBar(100, 20, 182, 15);
        Rect2i frame2Other = JadeBossBarTracker.getOtherBossBarsRect();

        assertSame(frame1Ebb, frame2Ebb);
        assertSame(frame1Other, frame2Other);
        assertEquals(200, frame2Ebb.getX());
        assertEquals(10, frame2Ebb.getY());
        assertEquals(80, frame2Ebb.getWidth());
        assertEquals(30, frame2Ebb.getHeight());
        assertEquals(100, frame2Other.getX());
        assertEquals(20, frame2Other.getY());
        assertEquals(182, frame2Other.getWidth());
        assertEquals(15, frame2Other.getHeight());
    }
}
