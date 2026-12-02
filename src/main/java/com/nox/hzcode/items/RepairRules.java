package com.nox.hzcode.items;

/** Pure anvil-repair calculations for scrap metal and weapon parts. */
public final class RepairRules {
    private RepairRules() {}

    public static int repairAmount(int maxDamage, boolean weaponPart) {
        if (maxDamage <= 0) return 0;
        return weaponPart ? maxDamage : Math.max(1, maxDamage / 3);
    }

    public static int repairedDamage(int currentDamage, int maxDamage, boolean weaponPart) {
        return Math.max(0, currentDamage - repairAmount(maxDamage, weaponPart));
    }

    public static int experienceCost(boolean weaponPart) {
        return weaponPart ? 4 : 1;
    }
}
