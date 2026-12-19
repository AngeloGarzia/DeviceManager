package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Résultat de l'application de la compression sur les PDF éligibles.
 */
@Data
@Builder
public class RegleJeuxCompressionApplyResponse {
    private int compressedCount;
    private int skippedCount;
    private long savedBytes;
    private List<RegleJeuxCompressionItem> items;
}
