package com.nox.hzcode.entities;

import java.util.UUID;

/** Small, testable rules that make mercenaries tactically different from soldiers. */
public final class MercenaryTactics {
    public static final double MIN_ENGAGE_DISTANCE = 12.0;
    public static final double MAX_ENGAGE_DISTANCE = 56.0;

    private MercenaryTactics() {}

    public static int escortSide(UUID id) {
        return (id.hashCode() & 1) == 0 ? 1 : -1;
    }

    public static double employerThreatScore(double ownerDistanceSq, double mercenaryDistanceSq) {
        return ownerDistanceSq * 4.0 + mercenaryDistanceSq;
    }
}
