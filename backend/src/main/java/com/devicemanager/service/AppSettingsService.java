package com.devicemanager.service;

import com.devicemanager.ai.AiPromptDefaults;
import com.devicemanager.ai.AiProviders;
import com.devicemanager.dto.AppSettingResponse;
import com.devicemanager.dto.AppSettingsUpdateRequest;
import com.devicemanager.entity.AppSetting;
import com.devicemanager.repository.AppSettingRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service de paramètres applicatifs persistés (Setup DeviceManager).
 * <p>
 * Initialise et met en cache messagerie, JWT, CORS, stockage et IA.
 * Global à l'application — indépendant du contexte atelier ({@code X-Atelier-Id}).
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AppSettingsService {

    public static final String MAIL_ENABLED = "MAIL_ENABLED";
    public static final String MAIL_FROM = "MAIL_FROM";
    public static final String MAIL_ADMIN_EMAIL = "MAIL_ADMIN_EMAIL";
    public static final String MAIL_HOST = "MAIL_HOST";
    public static final String MAIL_PORT = "MAIL_PORT";
    public static final String MAIL_USERNAME = "MAIL_USERNAME";
    public static final String MAIL_PASSWORD = "MAIL_PASSWORD";
    public static final String JWT_EXPIRATION_MS = "JWT_EXPIRATION_MS";
    public static final String CORS_ALLOWED_ORIGINS = "CORS_ALLOWED_ORIGINS";
    public static final String S3_ENABLED = "S3_ENABLED";
    public static final String S3_BUCKET = "S3_BUCKET";
    public static final String S3_REGION = "S3_REGION";
    public static final String LOCAL_UPLOAD_DIR = "LOCAL_UPLOAD_DIR";
    public static final String AI_ENABLED = "AI_ENABLED";
    public static final String AI_PROVIDER = "AI_PROVIDER";
    public static final String AI_API_KEY = "AI_API_KEY";
    public static final String AI_MODEL = "AI_MODEL";
    public static final String AI_SYSTEM_PROMPT = "AI_SYSTEM_PROMPT";
    public static final String AI_LABEL_EXTRACT_PROMPT = "AI_LABEL_EXTRACT_PROMPT";
    public static final String AI_FACTURE_EXTRACT_PROMPT = "AI_FACTURE_EXTRACT_PROMPT";
    public static final String AI_USAGE_PROMPT = "AI_USAGE_PROMPT";

    /** Catégorie Setup + page publique /confidentialite. */
    public static final String PRIVACY_CATEGORY = "RGPD / Mentions légales";
    public static final String PRIVACY_EDITOR_LEGAL = "PRIVACY_EDITOR_LEGAL";
    public static final String PRIVACY_PUBLICATION_DIRECTOR = "PRIVACY_PUBLICATION_DIRECTOR";
    public static final String PRIVACY_EDITOR_CONTACT = "PRIVACY_EDITOR_CONTACT";
    public static final String PRIVACY_HOSTING = "PRIVACY_HOSTING";
    public static final String PRIVACY_CONTROLLER = "PRIVACY_CONTROLLER";
    public static final String PRIVACY_PROCESSORS = "PRIVACY_PROCESSORS";
    public static final String PRIVACY_TRANSFER = "PRIVACY_TRANSFER";
    public static final String PRIVACY_RIGHTS_EMAIL = "PRIVACY_RIGHTS_EMAIL";
    public static final String PRIVACY_POSTAL_ADDRESS = "PRIVACY_POSTAL_ADDRESS";
    public static final String PRIVACY_LAST_UPDATED = "PRIVACY_LAST_UPDATED";

    /** Catégorie Setup — rappels métiers planifiés. */
    public static final String SCHED_CATEGORY = "Rappels planifiés";
    public static final String SCHED_ENABLED = "SCHED_ENABLED";
    public static final String SCHED_TIMEZONE = "SCHED_TIMEZONE";
    public static final String SCHED_VISITE_QUADRI_ENABLED = "SCHED_VISITE_QUADRI_ENABLED";
    public static final String SCHED_VISITE_QUADRI_HOUR = "SCHED_VISITE_QUADRI_HOUR";
    public static final String SCHED_VISITE_QUADRI_MINUTE = "SCHED_VISITE_QUADRI_MINUTE";
    public static final String SCHED_VISITE_QUADRI_WARN_DAYS = "SCHED_VISITE_QUADRI_WARN_DAYS";
    public static final String SCHED_ORDER_RELANC_ENABLED = "SCHED_ORDER_RELANC_ENABLED";
    public static final String SCHED_ORDER_RELANC_HOUR = "SCHED_ORDER_RELANC_HOUR";
    public static final String SCHED_ORDER_RELANC_MINUTE = "SCHED_ORDER_RELANC_MINUTE";
    public static final String SCHED_ORDER_RELANC_DAYS = "SCHED_ORDER_RELANC_DAYS";
    public static final String SCHED_ARRET_MAINT_ENABLED = "SCHED_ARRET_MAINT_ENABLED";
    public static final String SCHED_ARRET_MAINT_HOUR = "SCHED_ARRET_MAINT_HOUR";
    public static final String SCHED_ARRET_MAINT_MINUTE = "SCHED_ARRET_MAINT_MINUTE";
    public static final String SCHED_ARRET_MAINT_DAYS = "SCHED_ARRET_MAINT_DAYS";
    public static final String SCHED_TODO_RECURRENCE_ENABLED = "SCHED_TODO_RECURRENCE_ENABLED";
    public static final String SCHED_TODO_RECURRENCE_HOUR = "SCHED_TODO_RECURRENCE_HOUR";
    public static final String SCHED_TODO_RECURRENCE_MINUTE = "SCHED_TODO_RECURRENCE_MINUTE";
    public static final String SCHED_TODO_OVERDUE_ENABLED = "SCHED_TODO_OVERDUE_ENABLED";
    public static final String SCHED_TODO_OVERDUE_HOUR = "SCHED_TODO_OVERDUE_HOUR";
    public static final String SCHED_TODO_OVERDUE_MINUTE = "SCHED_TODO_OVERDUE_MINUTE";
    public static final String SCHED_ACTIVITY_REPORT_ENABLED = "SCHED_ACTIVITY_REPORT_ENABLED";
    public static final String SCHED_ACTIVITY_REPORT_PERIOD = "SCHED_ACTIVITY_REPORT_PERIOD";
    public static final String SCHED_ACTIVITY_REPORT_HOUR = "SCHED_ACTIVITY_REPORT_HOUR";
    public static final String SCHED_ACTIVITY_REPORT_MINUTE = "SCHED_ACTIVITY_REPORT_MINUTE";

    public static final List<String> PRIVACY_PUBLIC_KEYS = List.of(
            PRIVACY_EDITOR_LEGAL,
            PRIVACY_PUBLICATION_DIRECTOR,
            PRIVACY_EDITOR_CONTACT,
            PRIVACY_HOSTING,
            PRIVACY_CONTROLLER,
            PRIVACY_PROCESSORS,
            PRIVACY_TRANSFER,
            PRIVACY_RIGHTS_EMAIL,
            PRIVACY_POSTAL_ADDRESS,
            PRIVACY_LAST_UPDATED
    );

    private final AppSettingRepository appSettingRepository;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    @Value("${app.mail.enabled:false}")
    private String defaultMailEnabled;

    @Value("${app.mail.from:}")
    private String defaultMailFrom;

    @Value("${app.mail.admin-email:}")
    private String defaultMailAdminEmail;

    @Value("${spring.mail.host:}")
    private String defaultMailHost;

    @Value("${spring.mail.port:587}")
    private String defaultMailPort;

    @Value("${spring.mail.username:}")
    private String defaultMailUsername;

    @Value("${spring.mail.password:}")
    private String defaultMailPassword;

    @Value("${app.jwt.expiration-ms:86400000}")
    private String defaultJwtExpirationMs;

    @Value("${app.cors.allowed-origins:}")
    private String defaultCorsOrigins;

    @Value("${app.s3.enabled:false}")
    private String defaultS3Enabled;

    @Value("${app.s3.bucket:}")
    private String defaultS3Bucket;

    @Value("${app.s3.region:}")
    private String defaultS3Region;

    @Value("${app.s3.local-fallback-dir:uploads}")
    private String defaultLocalUploadDir;

    @Value("${app.ai.enabled:false}")
    private String defaultAiEnabled;

    @Value("${AI_DEFAULT_PROVIDER:openai}")
    private String defaultAiProvider;

    @Value("${AI_DEFAULT_MODEL:}")
    private String defaultAiModel;

    @Value("${OPENAI_CHAT_MODEL:gpt-4o-mini}")
    private String legacyOpenAiChatModel;

    /**
     * Initialise les paramètres manquants en base et recharge le cache au démarrage.
     */
    @PostConstruct
    public void initDefaults() {
        ensure(MAIL_ENABLED, defaultMailEnabled, "Activer l'envoi d'emails", "Messagerie", false);
        ensure(MAIL_FROM, defaultMailFrom, "Email expéditeur", "Messagerie", false);
        ensure(MAIL_ADMIN_EMAIL, defaultMailAdminEmail, "Email administrateur (destinataire)", "Messagerie", false);
        ensure(MAIL_HOST, defaultMailHost, "Serveur SMTP (hôte)", "Messagerie", false);
        ensure(MAIL_PORT, defaultMailPort, "Port SMTP", "Messagerie", false);
        ensure(MAIL_USERNAME, defaultMailUsername, "Identifiant SMTP", "Messagerie", false);
        ensure(MAIL_PASSWORD, defaultMailPassword, "Mot de passe SMTP", "Messagerie", true);
        ensure(JWT_EXPIRATION_MS, defaultJwtExpirationMs, "Durée du jeton JWT (ms)", "Sécurité", false);
        ensure(CORS_ALLOWED_ORIGINS, defaultCorsOrigins, "Origines CORS autorisées", "Sécurité", false);
        ensure(S3_ENABLED, defaultS3Enabled, "Activer le stockage objet (Cloudflare R2)", "Stockage", false);
        ensure(S3_BUCKET, defaultS3Bucket, "Bucket R2 / S3", "Stockage", false);
        ensure(S3_REGION, defaultS3Region, "Région (R2: auto)", "Stockage", false);
        ensure(LOCAL_UPLOAD_DIR, defaultLocalUploadDir, "Dossier local des uploads", "Stockage", false);

        String provider = AiProviders.normalizeProvider(defaultAiProvider);
        // Pas de catalogue de modèles en dur : seed éventuel via env, sinon vide (choix Setup online).
        String model = firstNonBlank(defaultAiModel, legacyOpenAiChatModel);

        ensure(AI_ENABLED, defaultAiEnabled, "Activer l'assistant IA", "Intelligence artificielle", false);
        ensure(AI_PROVIDER, provider, "Fournisseur IA", "Intelligence artificielle", false);
        ensure(AI_MODEL, model, "Modèle IA", "Intelligence artificielle", false);
        ensure(AI_SYSTEM_PROMPT, AiPromptDefaults.SYSTEM,
                "Prompt système (chat)", "Intelligence artificielle", false);
        ensure(AI_LABEL_EXTRACT_PROMPT, AiPromptDefaults.LABEL_EXTRACT,
                "Prompt scan étiquette (vision)", "Intelligence artificielle", false);
        ensure(AI_FACTURE_EXTRACT_PROMPT, AiPromptDefaults.FACTURE_EXTRACT,
                "Prompt scan facture (vision)", "Intelligence artificielle", false);
        ensure(AI_USAGE_PROMPT, AiPromptDefaults.USAGE,
                "Prompt rédaction usage (placeholders {{nom}}, {{reference}}, …)",
                "Intelligence artificielle", false);
        ensurePrivacyDefaults();
        ensureScheduleDefaults();
        migrateLegacyGeminiModel();
        // Clés API : uniquement batterie .env (GEMINI_API_KEY, OPENAI_API_KEY, …) — pas exposées dans Setup
        reloadCache();
    }

    private void ensureScheduleDefaults() {
        ensure(SCHED_ENABLED, "true",
                "Activer les rappels métiers planifiés", SCHED_CATEGORY, false);
        ensure(SCHED_TIMEZONE, "Europe/Paris",
                "Fuseau horaire des rappels (ex. Europe/Paris)", SCHED_CATEGORY, false);

        ensure(SCHED_VISITE_QUADRI_ENABLED, "true",
                "Visites quadri — activer le rappel mail", SCHED_CATEGORY, false);
        ensure(SCHED_VISITE_QUADRI_HOUR, "8",
                "Visites quadri — heure d'envoi (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_VISITE_QUADRI_MINUTE, "0",
                "Visites quadri — minute d'envoi (0-59)", SCHED_CATEGORY, false);
        ensure(SCHED_VISITE_QUADRI_WARN_DAYS, "7",
                "Visites quadri — jours avant échéance (WARN)", SCHED_CATEGORY, false);

        ensure(SCHED_ORDER_RELANC_ENABLED, "true",
                "Commandes — activer la relance mail", SCHED_CATEGORY, false);
        ensure(SCHED_ORDER_RELANC_HOUR, "8",
                "Commandes — heure d'envoi (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_ORDER_RELANC_MINUTE, "15",
                "Commandes — minute d'envoi (0-59)", SCHED_CATEGORY, false);
        ensure(SCHED_ORDER_RELANC_DAYS, "7",
                "Commandes — âge min. PENDING/SENT (jours)", SCHED_CATEGORY, false);

        ensure(SCHED_ARRET_MAINT_ENABLED, "true",
                "Arrêts maintenance — activer le rappel mail", SCHED_CATEGORY, false);
        ensure(SCHED_ARRET_MAINT_HOUR, "8",
                "Arrêts maintenance — heure d'envoi (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_ARRET_MAINT_MINUTE, "30",
                "Arrêts maintenance — minute d'envoi (0-59)", SCHED_CATEGORY, false);
        ensure(SCHED_ARRET_MAINT_DAYS, "3",
                "Arrêts maintenance — durée min. ouverte (jours)", SCHED_CATEGORY, false);

        ensure(SCHED_TODO_RECURRENCE_ENABLED, "true",
                "Todos récurrents — activer la matérialisation", SCHED_CATEGORY, false);
        ensure(SCHED_TODO_RECURRENCE_HOUR, "6",
                "Todos récurrents — heure (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_TODO_RECURRENCE_MINUTE, "30",
                "Todos récurrents — minute (0-59)", SCHED_CATEGORY, false);

        ensure(SCHED_TODO_OVERDUE_ENABLED, "true",
                "Todos en retard — activer le rappel mail", SCHED_CATEGORY, false);
        ensure(SCHED_TODO_OVERDUE_HOUR, "8",
                "Todos en retard — heure d'envoi (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_TODO_OVERDUE_MINUTE, "0",
                "Todos en retard — minute d'envoi (0-59)", SCHED_CATEGORY, false);

        ensure(SCHED_ACTIVITY_REPORT_ENABLED, "true",
                "Rapport d'activité — activer l'envoi mail", SCHED_CATEGORY, false);
        ensure(SCHED_ACTIVITY_REPORT_PERIOD, "WEEKLY",
                "Rapport d'activité — période (DAILY, WEEKLY, MONTHLY)", SCHED_CATEGORY, false);
        ensure(SCHED_ACTIVITY_REPORT_HOUR, "7",
                "Rapport d'activité — heure d'envoi (0-23)", SCHED_CATEGORY, false);
        ensure(SCHED_ACTIVITY_REPORT_MINUTE, "0",
                "Rapport d'activité — minute d'envoi (0-59)", SCHED_CATEGORY, false);
    }

    private void ensurePrivacyDefaults() {
        ensure(PRIVACY_EDITOR_LEGAL, "",
                "Éditeur — raison sociale, forme, capital, RCS, siège", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_PUBLICATION_DIRECTOR, "",
                "Directeur de la publication", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_EDITOR_CONTACT, "",
                "Contact éditeur (email / téléphone)", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_HOSTING, "",
                "Hébergeur(s) — nom et adresse", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_CONTROLLER, "",
                "Responsable du traitement", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_PROCESSORS, "",
                "Sous-traitants (ex. Render, MySQL managé, Cloudflare R2, Brevo/SMTP, fournisseur IA)", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_TRANSFER, "",
                "Transferts hors UE — localisation et garanties (CCT, etc.)", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_RIGHTS_EMAIL, "",
                "Email DPO / privacy (exercice des droits)", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_POSTAL_ADDRESS, "",
                "Adresse postale (contact RGPD)", PRIVACY_CATEGORY, false);
        ensure(PRIVACY_LAST_UPDATED, "15 septembre 2026",
                "Date de dernière mise à jour de la politique", PRIVACY_CATEGORY, false);
    }

    /**
     * Valeurs RGPD publiques pour la page /confidentialite (sans authentification).
     */
    @Transactional(readOnly = true)
    public Map<String, String> publicPrivacyValues() {
        Map<String, String> out = new HashMap<>();
        for (String key : PRIVACY_PUBLIC_KEYS) {
            out.put(key, get(key, ""));
        }
        return out;
    }

    /**
     * Passe les anciens modèles Gemini Flash par défaut vers {@code gemini-3.1-flash-lite}
     * (ou l'équivalent OpenRouter), sans écraser un choix Pro / custom.
     */
    private void migrateLegacyGeminiModel() {
        AppSetting providerSetting = appSettingRepository.findById(AI_PROVIDER).orElse(null);
        AppSetting modelSetting = appSettingRepository.findById(AI_MODEL).orElse(null);
        if (providerSetting == null || modelSetting == null) {
            return;
        }
        String provider = AiProviders.normalizeProvider(providerSetting.getSettingValue());
        String current = modelSetting.getSettingValue() == null ? "" : modelSetting.getSettingValue().trim();
        String target = switch (provider) {
            case "gemini" -> Set.of(
                    "gemini-2.0-flash",
                    "gemini-2.0-flash-lite",
                    "gemini-2.5-flash",
                    "gemini-1.5-flash"
            ).contains(current) ? "gemini-3.1-flash-lite" : null;
            case "openrouter" -> Set.of(
                    "google/gemini-2.0-flash-001",
                    "google/gemini-2.5-flash",
                    "google/gemini-2.5-flash-preview"
            ).contains(current) ? "google/gemini-3.1-flash-lite" : null;
            default -> null;
        };
        if (target == null || target.equals(current)) {
            return;
        }
        modelSetting.setSettingValue(target);
        appSettingRepository.save(modelSetting);
        log.info("Migration IA — AI_MODEL {} → {} (fournisseur {})", current, target, provider);
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }

    /**
     * Liste tous les paramètres (clé API IA exclue, secrets masqués).
     *
     * @return réglages triés par catégorie et libellé
     */
    @Transactional(readOnly = true)
    public List<AppSettingResponse> list() {
        return appSettingRepository.findAllByOrderByCategoryAscLabelAsc().stream()
                .filter(s -> !AI_API_KEY.equals(s.getSettingKey()))
                .map(this::toResponse)
                .toList();
    }

    /**
     * Met à jour les valeurs fournies et retourne la liste actualisée.
     *
     * @param request mappe clé → nouvelle valeur
     * @return paramètres après mise à jour
     */
    public List<AppSettingResponse> update(AppSettingsUpdateRequest request) {
        Map<String, String> values = request.getValues() == null ? Map.of() : request.getValues();
        int updated = 0;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            AppSetting setting = appSettingRepository.findById(entry.getKey()).orElse(null);
            if (setting == null) {
                continue;
            }
            String value = entry.getValue() == null ? "" : entry.getValue().trim();
            if (setting.isSecretValue() && (value.isBlank() || "********".equals(value))) {
                continue;
            }
            if (SCHED_ACTIVITY_REPORT_PERIOD.equals(entry.getKey())) {
                value = normalizeActivityReportPeriod(value);
            }
            setting.setSettingValue(value);
            appSettingRepository.save(setting);
            updated++;
        }
        reloadCache();
        if (updated > 0) {
            log.info("Modification en base — Paramètres applicatifs ({} clé(s) mise(s) à jour)", updated);
        }
        return list();
    }

    /**
     * Lit une valeur textuelle depuis le cache (avec repli).
     *
     * @param key clé du paramètre
     * @param fallback valeur par défaut si absente ou vide
     * @return valeur effective
     */
    public String get(String key, String fallback) {
        String value = cache.get(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    /**
     * Lit un booléen depuis le cache ({@code true}, {@code 1}, {@code yes} acceptés).
     *
     * @param key clé du paramètre
     * @param fallback valeur par défaut si absente
     * @return valeur booléenne interprétée
     */
    public boolean getBoolean(String key, boolean fallback) {
        String value = get(key, null);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return Boolean.parseBoolean(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    /**
     * Lit un entier long depuis le cache.
     *
     * @param key clé du paramètre
     * @param fallback valeur par défaut si absente ou non numérique
     * @return valeur numérique
     */
    public long getLong(String key, long fallback) {
        try {
            return Long.parseLong(get(key, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static String normalizeActivityReportPeriod(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if ("DAILY".equals(normalized) || "WEEKLY".equals(normalized) || "MONTHLY".equals(normalized)) {
            return normalized;
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Période du rapport d'activité invalide (DAILY, WEEKLY ou MONTHLY).");
    }

    private void ensure(String key, String value, String label, String category, boolean secret) {
        if (appSettingRepository.existsById(key)) {
            return;
        }
        appSettingRepository.save(AppSetting.builder()
                .settingKey(key)
                .settingValue(value == null ? "" : value)
                .label(label)
                .category(category)
                .secretValue(secret)
                .build());
    }

    private void reloadCache() {
        Map<String, String> next = new HashMap<>();
        for (AppSetting setting : appSettingRepository.findAll()) {
            next.put(setting.getSettingKey(), setting.getSettingValue() == null ? "" : setting.getSettingValue());
        }
        cache.clear();
        cache.putAll(next);
    }

    private AppSettingResponse toResponse(AppSetting setting) {
        String value = setting.getSettingValue() == null ? "" : setting.getSettingValue();
        if (setting.isSecretValue() && !value.isBlank()) {
            value = "********";
        }
        return AppSettingResponse.builder()
                .key(setting.getSettingKey())
                .value(value)
                .label(setting.getLabel())
                .category(setting.getCategory())
                .secret(setting.isSecretValue())
                .build();
    }
}
