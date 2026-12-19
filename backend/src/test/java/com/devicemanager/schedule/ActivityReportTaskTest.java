package com.devicemanager.schedule;

import com.devicemanager.dto.ActivityReportSendResponse;
import com.devicemanager.service.ActivityReportService;
import com.devicemanager.service.AppSettingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityReportTaskTest {

    @Mock private ScheduledJobSupport scheduledJobSupport;
    @Mock private AppSettingsService appSettingsService;
    @Mock private ActivityReportService activityReportService;
    @InjectMocks private ActivityReportTask task;

    @BeforeEach
    void setUp() {
        lenient().when(scheduledJobSupport.isSchedulingGloballyEnabled()).thenReturn(true);
        lenient().when(appSettingsService.getBoolean(AppSettingsService.SCHED_ACTIVITY_REPORT_ENABLED, true))
                .thenReturn(true);
        lenient().when(scheduledJobSupport.isDueToday(
                AppSettingsService.SCHED_ACTIVITY_REPORT_HOUR,
                AppSettingsService.SCHED_ACTIVITY_REPORT_MINUTE,
                7, 0)).thenReturn(true);
    }

    @Test
    void run_skipsWhenDisabled() {
        when(appSettingsService.getBoolean(AppSettingsService.SCHED_ACTIVITY_REPORT_ENABLED, true))
                .thenReturn(false);
        task.run();
        verify(activityReportService, never()).sendLastClosedPeriod();
    }

    @Test
    void run_sendsWhenDue() {
        when(activityReportService.sendLastClosedPeriod()).thenReturn(
                ActivityReportSendResponse.builder().periodKey("2026-W50").mailCount(1).casinoCount(1).build());
        task.run();
        verify(activityReportService).sendLastClosedPeriod();
    }
}
