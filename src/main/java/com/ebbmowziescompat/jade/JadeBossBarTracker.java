package com.ebbmowziescompat.jade;

import net.minecraft.client.renderer.Rect2i;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks the exact screen-space bounding box of Enhanced Boss Bars (and any non-Enhanced boss bars
 * rendered on the same frame) so Jade's {@code PUSH_DOWN}, {@code HIDE_TOOLTIP}, and
 * {@code HIDE_BOSS_BAR} overlap modes behave accurately with zero per-frame heap allocations.
 */
public final class JadeBossBarTracker {
    public static final int TOOLTIP_PADDING = 4;

    private static final Rect2i REUSABLE_EBB_RECT = new Rect2i(0, 0, 0, 0);
    private static final Rect2i REUSABLE_OTHER_RECT = new Rect2i(0, 0, 0, 0);
    private static final Rect2i REUSABLE_COMBINED_RECT = new Rect2i(0, 0, 0, 0);

    private static boolean trackingEnhancedBossBars;
    private static float activeScale = 1.0F;
    private static float activeScaleCenterX;
    private static float activeScaleCenterY;

    private static boolean ebbHasBounds;
    private static float ebbMinX;
    private static float ebbMinY;
    private static float ebbMaxX;
    private static float ebbMaxY;

    @Nullable
    private static Rect2i enhancedBossBarsRect;
    @Nullable
    private static Rect2i otherBossBarsRect;

    @Nullable
    private static Object pendingEbbEvent;
    private static boolean pendingEbbEventWasCanceled;
    @Nullable
    private static Object lastCanceledByEbbEvent;

    private JadeBossBarTracker() {
    }

    public static boolean isTrackingEnhancedBossBars() {
        return trackingEnhancedBossBars;
    }

    public static void beginEnhancedBossBarsFrame() {
        trackingEnhancedBossBars = true;
        activeScale = 1.0F;
        activeScaleCenterX = 0.0F;
        activeScaleCenterY = 0.0F;
        ebbHasBounds = false;
        ebbMinX = Float.POSITIVE_INFINITY;
        ebbMinY = Float.POSITIVE_INFINITY;
        ebbMaxX = Float.NEGATIVE_INFINITY;
        ebbMaxY = Float.NEGATIVE_INFINITY;
        enhancedBossBarsRect = null;
        otherBossBarsRect = null;
        pendingEbbEvent = null;
        pendingEbbEventWasCanceled = false;
        lastCanceledByEbbEvent = null;
    }

    public static void pushScale(float scale, float centerX, float centerY) {
        if (!trackingEnhancedBossBars) {
            return;
        }
        activeScale = scale;
        activeScaleCenterX = centerX;
        activeScaleCenterY = centerY;
    }

    public static void popScale() {
        if (!trackingEnhancedBossBars) {
            return;
        }
        activeScale = 1.0F;
        activeScaleCenterX = 0.0F;
        activeScaleCenterY = 0.0F;
    }

    public static void recordDrawRect(int x, int y, int width, int height) {
        if (!trackingEnhancedBossBars || width <= 0 || height <= 0) {
            return;
        }
        float tx1 = activeScaleCenterX + (x - activeScaleCenterX) * activeScale;
        float ty1 = activeScaleCenterY + (y - activeScaleCenterY) * activeScale;
        float tx2 = activeScaleCenterX + (x + width - activeScaleCenterX) * activeScale;
        float ty2 = activeScaleCenterY + (y + height - activeScaleCenterY) * activeScale;

        float minX = Math.min(tx1, tx2);
        float minY = Math.min(ty1, ty2);
        float maxX = Math.max(tx1, tx2);
        float maxY = Math.max(ty1, ty2);

        if (!ebbHasBounds) {
            ebbHasBounds = true;
            ebbMinX = minX;
            ebbMinY = minY;
            ebbMaxX = maxX;
            ebbMaxY = maxY;
        } else {
            ebbMinX = Math.min(ebbMinX, minX);
            ebbMinY = Math.min(ebbMinY, minY);
            ebbMaxX = Math.max(ebbMaxX, maxX);
            ebbMaxY = Math.max(ebbMaxY, maxY);
        }
    }

    public static void endEnhancedBossBarsFrame() {
        trackingEnhancedBossBars = false;
        activeScale = 1.0F;
        activeScaleCenterX = 0.0F;
        activeScaleCenterY = 0.0F;

        if (!ebbHasBounds) {
            enhancedBossBarsRect = null;
            return;
        }
        int minX = Math.max(0, (int) Math.floor(ebbMinX));
        int minY = Math.max(0, (int) Math.floor(ebbMinY));
        int maxX = (int) Math.ceil(ebbMaxX);
        int maxY = (int) Math.ceil(ebbMaxY);
        if (maxX > minX && maxY > minY) {
            setRect(REUSABLE_EBB_RECT, minX, minY, maxX - minX, maxY - minY);
            enhancedBossBarsRect = REUSABLE_EBB_RECT;
        } else {
            enhancedBossBarsRect = null;
        }
    }

    public static void beginEbbBossEventCheck(Object event, boolean canceledBefore) {
        pendingEbbEvent = event;
        pendingEbbEventWasCanceled = canceledBefore;
    }

    public static void endEbbBossEventCheck(Object event, boolean canceledAfter) {
        if (event != null && event == pendingEbbEvent) {
            boolean wasCanceledBefore = pendingEbbEventWasCanceled;
            pendingEbbEvent = null;
            pendingEbbEventWasCanceled = false;
            if (!wasCanceledBefore && canceledAfter) {
                lastCanceledByEbbEvent = event;
            }
        }
    }

    public static boolean consumeCanceledByEnhancedBossBars(Object event) {
        if (event != null && event == lastCanceledByEbbEvent) {
            lastCanceledByEbbEvent = null;
            return true;
        }
        return false;
    }

    public static void recordOtherBossBar(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (otherBossBarsRect == null) {
            setRect(REUSABLE_OTHER_RECT, x, y, width, height);
            otherBossBarsRect = REUSABLE_OTHER_RECT;
        } else {
            int minX = Math.min(otherBossBarsRect.getX(), x);
            int minY = Math.min(otherBossBarsRect.getY(), y);
            int maxX = Math.max(otherBossBarsRect.getX() + otherBossBarsRect.getWidth(), x + width);
            int maxY = Math.max(otherBossBarsRect.getY() + otherBossBarsRect.getHeight(), y + height);
            setRect(REUSABLE_OTHER_RECT, minX, minY, maxX - minX, maxY - minY);
        }
    }

    public static boolean hasEnhancedBossBars() {
        return enhancedBossBarsRect != null;
    }

    @Nullable
    public static Rect2i getEnhancedBossBarsRect() {
        return enhancedBossBarsRect;
    }

    @Nullable
    public static Rect2i getOtherBossBarsRect() {
        return otherBossBarsRect;
    }

    @Nullable
    public static Rect2i getCombinedBossBarRect() {
        if (enhancedBossBarsRect == null) {
            return otherBossBarsRect;
        }
        if (otherBossBarsRect == null) {
            return enhancedBossBarsRect;
        }
        int minX = Math.min(enhancedBossBarsRect.getX(), otherBossBarsRect.getX());
        int minY = Math.min(enhancedBossBarsRect.getY(), otherBossBarsRect.getY());
        int maxX = Math.max(
                enhancedBossBarsRect.getX() + enhancedBossBarsRect.getWidth(),
                otherBossBarsRect.getX() + otherBossBarsRect.getWidth()
        );
        int maxY = Math.max(
                enhancedBossBarsRect.getY() + enhancedBossBarsRect.getHeight(),
                otherBossBarsRect.getY() + otherBossBarsRect.getHeight()
        );
        setRect(REUSABLE_COMBINED_RECT, minX, minY, maxX - minX, maxY - minY);
        return REUSABLE_COMBINED_RECT;
    }

    public static void pushDownTooltipIfOverlapping(Rect2i expectedRect, int screenHeight) {
        pushDownTooltipIfOverlapping(expectedRect, enhancedBossBarsRect, otherBossBarsRect, screenHeight);
    }

    public static void pushDownTooltipIfOverlapping(
            Rect2i expectedRect,
            @Nullable Rect2i primaryRect,
            @Nullable Rect2i secondaryRect,
            int screenHeight
    ) {
        if (expectedRect == null || (primaryRect == null && secondaryRect == null)) {
            return;
        }

        boolean overlappedAny = false;
        int originalY = expectedRect.getY();
        int candidateY = originalY;
        int tooltipHeight = expectedRect.getHeight();
        int maxY = Math.max(0, screenHeight - tooltipHeight);

        // Iteratively push down past any overlapping boss bar rect (at most 2 rects, strictly monotone).
        for (int pass = 0; pass < 2; pass++) {
            boolean moved = false;
            if (primaryRect != null && intersects(expectedRect.getX(), candidateY, expectedRect.getWidth(), tooltipHeight, primaryRect)) {
                overlappedAny = true;
                int nextY = primaryRect.getY() + primaryRect.getHeight() + TOOLTIP_PADDING;
                if (nextY > candidateY) {
                    candidateY = nextY;
                    moved = true;
                }
            }
            if (secondaryRect != null && intersects(expectedRect.getX(), candidateY, expectedRect.getWidth(), tooltipHeight, secondaryRect)) {
                overlappedAny = true;
                int nextY = secondaryRect.getY() + secondaryRect.getHeight() + TOOLTIP_PADDING;
                if (nextY > candidateY) {
                    candidateY = nextY;
                    moved = true;
                }
            }
            if (!moved) {
                break;
            }
        }

        if (!overlappedAny) {
            return;
        }

        if (candidateY <= maxY) {
            expectedRect.setY(candidateY);
            return;
        }

        // Pushing below goes off the bottom of the screen (e.g. boss bar positioned at bottom):
        // try placing the tooltip cleanly above the overlapping boss bar(s).
        int aboveY = Integer.MAX_VALUE;
        if (primaryRect != null && intersects(expectedRect.getX(), originalY, expectedRect.getWidth(), tooltipHeight, primaryRect)) {
            aboveY = Math.min(aboveY, primaryRect.getY() - tooltipHeight - TOOLTIP_PADDING);
        }
        if (secondaryRect != null && intersects(expectedRect.getX(), originalY, expectedRect.getWidth(), tooltipHeight, secondaryRect)) {
            aboveY = Math.min(aboveY, secondaryRect.getY() - tooltipHeight - TOOLTIP_PADDING);
        }
        if (aboveY >= 0 && aboveY != Integer.MAX_VALUE) {
            expectedRect.setY(aboveY);
        } else {
            expectedRect.setY(maxY);
        }
    }

    public static void endFrame() {
        trackingEnhancedBossBars = false;
        activeScale = 1.0F;
        activeScaleCenterX = 0.0F;
        activeScaleCenterY = 0.0F;
        ebbHasBounds = false;
        enhancedBossBarsRect = null;
        otherBossBarsRect = null;
        pendingEbbEvent = null;
        pendingEbbEventWasCanceled = false;
        lastCanceledByEbbEvent = null;
    }

    private static void setRect(Rect2i target, int x, int y, int width, int height) {
        target.setPosition(x, y);
        target.setWidth(width);
        target.setHeight(height);
    }

    static boolean intersects(int x, int y, int width, int height, Rect2i other) {
        if (width <= 0 || height <= 0 || other.getWidth() <= 0 || other.getHeight() <= 0) {
            return false;
        }
        int rx = other.getX();
        int ry = other.getY();
        int rw = rx + other.getWidth();
        int rh = ry + other.getHeight();
        return rw > x && rh > y && (x + width) > rx && (y + height) > ry;
    }
}
