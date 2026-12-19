package com.devicemanager.service;

import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.dto.ParcInformatiqueSummary;
import com.devicemanager.dto.ParcPublicShareDto;
import com.devicemanager.dto.ParcPublicShareSendResponse;
import com.devicemanager.dto.PublicParcResponse;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.ParcPublicShare;
import com.devicemanager.entity.User;
import com.devicemanager.mail.EmailSendResult;
import com.devicemanager.mail.TransactionalMail;
import com.devicemanager.mail.templates.ParcPublicShareEmail;
import com.devicemanager.repository.ParcInformatiqueRepository;
import com.devicemanager.repository.ParcPublicShareRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.JwtService;
import com.devicemanager.security.Roles;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * Liens e-mail de consultation lecture seule d'un parc informatique.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ParcPublicShareService {

    private final ParcPublicShareRepository shareRepository;
    private final ParcInformatiqueRepository parcRepository;
    private final UserRepository userRepository;
    private final ParcInformatiqueService parcService;
    private final MachineInformatiqueService machineService;
    private final JwtService jwtService;
    private final TransactionalMail transactionalMail;

    @Value("${app.frontend-base-url:}")
    private String frontendBaseUrl;

    @Value("${app.cors.allowed-origins:}")
    private String corsAllowedOrigins;

    /**
     * Liste les liens actifs du parc courant.
     *
     * @param username administrateur
     * @return liens actifs
     */
    @Transactional(readOnly = true)
    public List<ParcPublicShareDto> list(String username) {
        User user = requireAdmin(username);
        ParcInformatique parc = parcService.requireCurrentParc(user);
        return shareRepository.findByParcIdAndRevokedAtIsNullOrderByCreatedAtDesc(parc.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Crée un lien et l'envoie par e-mail. Un lien précédent pour le même e-mail est révoqué.
     *
     * @param username administrateur
     * @param email destinataire
     * @return lien créé et statut d'envoi
     */
    @Transactional
    public ParcPublicShareSendResponse send(String username, String email) {
        User user = requireAdmin(username);
        ParcInformatique parc = loadParc(parcService.requireCurrentParc(user).getId());
        String normalized = normalizeEmail(email);
        String baseUrl = resolveFrontendBaseUrl();
        if (baseUrl == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "URL frontend manquante (APP_FRONTEND_BASE_URL ou CORS). Impossible d'envoyer le lien.");
        }
        Instant now = Instant.now();
        for (ParcPublicShare previous : shareRepository
                .findByParcIdAndEmailIgnoreCaseAndRevokedAtIsNull(parc.getId(), normalized)) {
            previous.setRevokedAt(now);
        }
        String rawToken = jwtService.generateRefreshTokenValue();
        ParcPublicShare saved = shareRepository.saveAndFlush(ParcPublicShare.builder()
                .parc(parc)
                .email(normalized)
                .tokenHash(jwtService.hashToken(rawToken))
                .createdBy(username)
                .createdAt(now)
                .lastSentAt(now)
                .build());
        String publicPath = "/public/parc/" + rawToken;
        String publicUrl = baseUrl + publicPath;
        String casinoNom = parc.getCasino() != null ? parc.getCasino().getNom() : "";
        EmailSendResult mail = transactionalMail.sendParcPublicShare(
                normalized,
                new ParcPublicShareEmail.Context(casinoNom, parc.getNom(), publicUrl));
        log.info("Lien public parc créé id={} parc={} destinataire={} par={}",
                saved.getId(), parc.getId(), normalized, username);
        return ParcPublicShareSendResponse.builder()
                .share(toDto(saved))
                .publicPath(publicPath)
                .publicUrl(publicUrl)
                .mailSent(mail.ok() && !mail.skipped())
                .simulated(mail.skipped())
                .message(mailMessage(mail, normalized))
                .build();
    }

    /**
     * Révoque un lien du parc courant.
     *
     * @param username administrateur
     * @param id lien
     */
    @Transactional
    public void revoke(String username, Long id) {
        User user = requireAdmin(username);
        ParcInformatique parc = parcService.requireCurrentParc(user);
        ParcPublicShare share = shareRepository.findByIdAndParcId(id, parc.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lien introuvable"));
        if (share.getRevokedAt() == null) {
            share.setRevokedAt(Instant.now());
            log.info("Lien public parc révoqué id={} parc={} par={}", id, parc.getId(), username);
        }
    }

    /**
     * Consultation publique du parc entier.
     *
     * @param token jeton brut
     * @return parc et machines, sans mots de passe
     */
    @Transactional(readOnly = true)
    public PublicParcResponse publicParc(String token) {
        ParcInformatique parc = requireActiveParc(token);
        ParcInformatiqueSummary summary = parcService.toSummary(parc);
        if (summary.getResponsables() != null) {
            summary.getResponsables().forEach(responsable -> responsable.setEmail(null));
        }
        return PublicParcResponse.builder()
                .parc(summary)
                .machines(machineService.listForParc(parc, null, null))
                .build();
    }

    /**
     * Consultation publique d'une machine du parc lié au jeton.
     *
     * @param token jeton brut
     * @param machineId machine
     * @return fiche machine sans mot de passe
     */
    @Transactional(readOnly = true)
    public MachineInformatiqueResponse publicMachine(String token, Long machineId) {
        return machineService.getForParc(requireActiveParc(token), machineId);
    }

    private ParcInformatique requireActiveParc(String token) {
        if (token == null || token.isBlank()) {
            throw invalidLink();
        }
        ParcPublicShare share = shareRepository.findByTokenHashWithParc(jwtService.hashToken(token.trim()))
                .orElseThrow(this::invalidLink);
        if (!share.isActive()) {
            throw invalidLink();
        }
        ParcInformatique parc = share.getParc();
        if (parc == null || !parc.isUtilise()) {
            throw invalidLink();
        }
        return loadParc(parc.getId());
    }

    private ParcInformatique loadParc(Long id) {
        return parcRepository.findByIdWithCasino(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parc introuvable"));
    }

    private User requireAdmin(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
        if (!Roles.isAdminLike(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul un administrateur peut partager le parc informatique.");
        }
        return user;
    }

    private ParcPublicShareDto toDto(ParcPublicShare share) {
        return ParcPublicShareDto.builder()
                .id(share.getId())
                .email(share.getEmail())
                .createdAt(share.getCreatedAt())
                .lastSentAt(share.getLastSentAt())
                .build();
    }

    private String resolveFrontendBaseUrl() {
        String configured = trimTrailingSlash(frontendBaseUrl);
        if (configured != null) {
            return configured;
        }
        if (corsAllowedOrigins == null || corsAllowedOrigins.isBlank()) {
            return null;
        }
        for (String part : corsAllowedOrigins.split(",")) {
            String origin = trimTrailingSlash(part);
            if (origin != null) {
                return origin;
            }
        }
        return null;
    }

    private static String mailMessage(EmailSendResult mail, String email) {
        if (mail.skipped()) {
            return "E-mail simulé (messagerie désactivée). Le lien de consultation a été créé.";
        }
        if (mail.ok()) {
            return "Lien de consultation envoyé à " + email + ".";
        }
        return "Le lien a été créé, mais l'e-mail n'a pas pu être envoyé.";
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'e-mail est obligatoire.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String trimTrailingSlash(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isBlank()) {
            return null;
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isBlank() ? null : trimmed;
    }

    private ResponseStatusException invalidLink() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Lien invalide ou révoqué.");
    }
}
