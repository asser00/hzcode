package com.nox.hzcode.entities;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/** Pure validation shared by recruitment and command authorization. */
public final class RecruitmentRules {
    private RecruitmentRules() {}

    public static boolean canPay(boolean paymentItemValid, int availablePayment, int requiredPayment) {
        return paymentItemValid && requiredPayment > 0 && availablePayment >= requiredPayment;
    }

    public static boolean isOwner(@Nullable UUID owner, @Nullable UUID candidate) {
        return owner != null && owner.equals(candidate);
    }
}
