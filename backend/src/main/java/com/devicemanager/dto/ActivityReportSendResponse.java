package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Résultat d'un envoi manuel du rapport d'activité.
 */
@Data
@Builder
public class ActivityReportSendResponse {
    private String periodKey;
    private String periodLabel;
    private int casinoCount;
    private int mailCount;
    private String message;
}
