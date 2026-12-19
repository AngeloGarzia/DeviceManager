package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue publique lecture seule d'un parc informatique.
 */
@Data
@Builder
public class PublicParcResponse {
    private ParcInformatiqueSummary parc;
    @Builder.Default
    private List<MachineInformatiqueResponse> machines = new ArrayList<>();
}
