package com.sipeka.client.util;

import javax.swing.Timer;
import java.awt.Component;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * SRP: penggerak animasi pulse ringan bersama (untuk dot status "Online" & badge "LIVE")
 * di Event Dispatch Thread sehingga hemat resource dan tersinkronisasi halus.
 */
public final class PulseAnimator {

    private static final int FRAME_DELAY_MS = 65;
    private static final double STEP_RADIANS = 0.22;

    private static final Set<Component> TARGETS = new CopyOnWriteArraySet<>();
    private static double phaseRadians;
    private static Timer timer;

    private PulseAnimator() {
        // Utility class
    }

    /** Mendaftarkan komponen agar di-repaint mengikuti siklus pulse selama tampil di layar. */
    public static void register(Component component) {
        if (component == null) {
            return;
        }
        TARGETS.add(component);
        ensureTimerStarted();
    }

    /** Nilai pulse 0.0 .. 1.0 berbentuk gelombang sinus halus. */
    public static float currentPulse() {
        return (float) ((Math.sin(phaseRadians) + 1.0) * 0.5);
    }

    private static void ensureTimerStarted() {
        if (timer != null) {
            if (!timer.isRunning()) {
                timer.start();
            }
            return;
        }
        timer = new Timer(FRAME_DELAY_MS, e -> tick());
        timer.setCoalesce(true);
        timer.start();
    }

    private static void tick() {
        phaseRadians = (phaseRadians + STEP_RADIANS) % (Math.PI * 2.0);
        boolean anyShowing = false;
        for (Component target : TARGETS) {
            if (target.isShowing()) {
                anyShowing = true;
                target.repaint();
            }
        }
        if (!anyShowing && TARGETS.isEmpty() && timer != null) {
            timer.stop();
        }
    }
}
