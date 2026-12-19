package com.devicemanager.schedule;

import com.devicemanager.service.ActivityReportService;
import com.devicemanager.service.AppSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Envoie le rapport d'activité de la période close
 * aux comptes autorisés à recevoir les mails.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ActivityReportTask {

    private final ScheduledJobSupport scheduledJobSupport;
    private final AppSettingsService appSettingsService;
    private final ActivityReportService activityReportService;

    @Scheduled(cron = "${app.schedule.tick-cron:0 * * * * *}")
    public void run() {
        if (!scheduledJobSupport.isSchedulingGloballyEnabled()) {
            return;
        }
        if (!appSettingsService.getBoolean(AppSettingsService.SCHED_ACTIVITY_REPORT_ENABLED, true)) {
            return;
        }
        if (!scheduledJobSupport.isDueToday(
                AppSettingsService.SCHED_ACTIVITY_REPORT_HOUR,
                AppSettingsService.SCHED_ACTIVITY_REPORT_MINUTE,
                7, 0)) {
            return;
        }
        var result = activityReportService.sendLastClosedPeriod();
        if (result.getMailCount() > 0) {
            log.info("Rapport d'activité {} — {} mail(s), {} casino(s)",
                    result.getPeriodKey(), result.getMailCount(), result.getCasinoCount());
        }
    }
}
