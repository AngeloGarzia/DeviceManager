package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Diagnostic de compression d'un document de règle de jeux.
 */
@Data
@Builder
public class RegleJeuxCompressionItem {
    private Long id;
    private String label;
    private String originalName;
    private String contentType;
    private Long originalBytes;
    private Long compressedBytes;
    private Long savingsBytes;
    private Integer savingsPercent;
    private boolean compressible;
    /** COMPRESSIBLE, ALREADY_COMPACT, NOT_PDF, MISSING, UNREADABLE, PROTECTED, APPLIED, SKIPPED. */
    private String status;
    private String detail;
}
