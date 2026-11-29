package com.nox.hzcode.entities;

import java.util.Locale;

/** Player-selectable orders for tamed HZCODE units. */
public enum EntityOrder {
    FOLLOW,
    STAY,
    DEFEND;

    public static EntityOrder parse(String value) {
        if (value == null) return null;
        try {
            return EntityOrder.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public static EntityOrder fromOrdinal(int ordinal) {
        EntityOrder[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : FOLLOW;
    }
}
