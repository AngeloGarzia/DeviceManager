package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Résultat du scan de compression de tous les documents de règles de jeux.
 */
@Data
@Builder
public class RegleJeuxCompressionScanResponse {
    private int scanned;
    private int compressibleCount;
    private long currentTotalBytes;
    private long estimatedTotalBytes;
    private long estimatedSavingsBytes;
    private List<RegleJeuxCompressionItem> items;
}
