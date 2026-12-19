package com.devicemanager.service;

import java.util.Locale;

/**
 * Périodicité du rapport d'activité : quotidienne, hebdomadaire ou mensuelle.
 */
public enum ActivityReportPeriod {
    DAILY,
    WEEKLY,
    MONTHLY;

    public static ActivityReportPeriod parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return WEEKLY;
        }
        try {
            return ActivityReportPeriod.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return WEEKLY;
        }
    }

    public String label() {
        return switch (this) {
            case DAILY -> "quotidien";
            case WEEKLY -> "hebdomadaire";
            case MONTHLY -> "mensuel";
        };
    }
}
