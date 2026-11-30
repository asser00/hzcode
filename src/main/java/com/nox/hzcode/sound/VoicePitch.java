package com.nox.hzcode.sound;

/** Deterministic per-unit pitch variation so voices are stable but not identical. */
public final class VoicePitch {
    private VoicePitch() {}

    public static float forVariant(boolean female, long seed) {
        float base = female ? 1.35f : 0.95f;
        float variation = ((seed % 9) - 4) * 0.01f;
        return base + variation;
    }
}
