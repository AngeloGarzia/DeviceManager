package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Résultat de l'envoi d'un lien de consultation du parc.
 */
@Data
@Builder
public class ParcPublicShareSendResponse {
    private ParcPublicShareDto share;
    /** Chemin SPA relatif, ex. {@code /public/parc/abc…}. */
    private String publicPath;
    /** URL absolue envoyée par e-mail, lorsque la base frontend est connue. */
    private String publicUrl;
    private boolean mailSent;
    private boolean simulated;
    private String message;
}
