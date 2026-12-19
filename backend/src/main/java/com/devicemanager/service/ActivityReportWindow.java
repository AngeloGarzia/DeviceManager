package com.devicemanager.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;

/**
 * Fenêtre close couverte par un rapport (la période précédente, déjà terminée).
 */
public record ActivityReportWindow(
        ActivityReportPeriod period,
        LocalDate from,
        LocalDate to,
        String key,
        String label) {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static ActivityReportWindow lastClosed(ActivityReportPeriod period, LocalDate today) {
        ActivityReportPeriod resolved = period == null ? ActivityReportPeriod.WEEKLY : period;
        LocalDate reference = today == null ? LocalDate.now() : today;
        return switch (resolved) {
            case DAILY -> {
                LocalDate day = reference.minusDays(1);
                yield new ActivityReportWindow(
                        resolved, day, day, day.toString(), "journée du " + day.format(DAY));
            }
            case WEEKLY -> {
                LocalDate monday = reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate from = monday.minusWeeks(1);
                LocalDate to = monday.minusDays(1);
                int week = from.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
                int year = from.get(IsoFields.WEEK_BASED_YEAR);
                yield new ActivityReportWindow(
                        resolved,
                        from,
                        to,
                        year + "-W" + String.format("%02d", week),
                        "semaine du " + from.format(DAY) + " au " + to.format(DAY));
            }
            case MONTHLY -> {
                LocalDate first = reference.withDayOfMonth(1);
                LocalDate from = first.minusMonths(1);
                LocalDate to = first.minusDays(1);
                yield new ActivityReportWindow(
                        resolved,
                        from,
                        to,
                        String.format("%04d-%02d", from.getYear(), from.getMonthValue()),
                        "mois du " + from.format(DAY) + " au " + to.format(DAY));
            }
        };
    }
}
