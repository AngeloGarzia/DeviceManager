package com.devicemanager.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ActivityReportWindowTest {

    @Test
    void dailyCoversPreviousDay() {
        ActivityReportWindow window = ActivityReportWindow.lastClosed(
                ActivityReportPeriod.DAILY, LocalDate.of(2026, 12, 19));
        assertThat(window.from()).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(window.to()).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(window.key()).isEqualTo("2026-12-18");
    }

    @Test
    void weeklyCoversPreviousMondayToSunday() {
        ActivityReportWindow window = ActivityReportWindow.lastClosed(
                ActivityReportPeriod.WEEKLY, LocalDate.of(2026, 12, 19));
        assertThat(window.from()).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(window.to()).isEqualTo(LocalDate.of(2026, 12, 13));
        assertThat(window.key()).isEqualTo("2026-W50");
    }

    @Test
    void monthlyCoversPreviousCalendarMonth() {
        ActivityReportWindow window = ActivityReportWindow.lastClosed(
                ActivityReportPeriod.MONTHLY, LocalDate.of(2026, 12, 19));
        assertThat(window.from()).isEqualTo(LocalDate.of(2026, 11, 1));
        assertThat(window.to()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(window.key()).isEqualTo("2026-11");
    }

    @Test
    void unknownPeriodFallsBackToWeekly() {
        assertThat(ActivityReportPeriod.parse("annuel")).isEqualTo(ActivityReportPeriod.WEEKLY);
        assertThat(ActivityReportPeriod.parse("monthly")).isEqualTo(ActivityReportPeriod.MONTHLY);
    }
}
