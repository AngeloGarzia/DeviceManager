package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Lien de consultation du parc, sans le jeton brut.
 */
@Data
@Builder
public class ParcPublicShareDto {
    private Long id;
    private String email;
    private Instant createdAt;
    private Instant lastSentAt;
}
