package com.devicemanager.service;

import com.devicemanager.dto.ActivityReportSendResponse;
import com.devicemanager.entity.ArretMaintenance;
import com.devicemanager.entity.Atelier;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.Commande;
import com.devicemanager.entity.FitLigne;
import com.devicemanager.entity.Intervention;
import com.devicemanager.entity.InterventionTechnique;
import com.devicemanager.entity.MasEvenement;
import com.devicemanager.entity.MasEvenementType;
import com.devicemanager.entity.StockMouvement;
import com.devicemanager.entity.TodoNettoyageMasLigne;
import com.devicemanager.entity.TodoTache;
import com.devicemanager.entity.VisiteQuadritrimestrelle;
import com.devicemanager.mail.RenderedEmail;
import com.devicemanager.mail.templates.ActivityReportEmail;
import com.devicemanager.repository.ArretMaintenanceRepository;
import com.devicemanager.repository.AtelierRepository;
import com.devicemanager.repository.CommandeRepository;
import com.devicemanager.repository.FitLigneRepository;
import com.devicemanager.repository.InterventionRepository;
import com.devicemanager.repository.InterventionTechniqueRepository;
import com.devicemanager.repository.MasEvenementRepository;
import com.devicemanager.repository.StockMouvementRepository;
import com.devicemanager.repository.TodoNettoyageMasLigneRepository;
import com.devicemanager.repository.TodoTacheRepository;
import com.devicemanager.repository.VisiteQuadriRepository;
import com.devicemanager.schedule.ScheduledDigestMailer;
import com.devicemanager.schedule.ScheduledJobSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Construit et envoie le rapport d'activité d'un casino sur une période close.
 */
@Service
@RequiredArgsConstructor
public class ActivityReportService {

    public static final String JOB_KEY = "ACTIVITY_REPORT";
    static final int LINE_CAP = 250;

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AppSettingsService appSettingsService;
    private final AtelierRepository atelierRepository;
    private final InterventionTechniqueRepository interventionTechniqueRepository;
    private final InterventionRepository interventionRepository;
    private final ArretMaintenanceRepository arretMaintenanceRepository;
    private final VisiteQuadriRepository visiteQuadriRepository;
    private final FitLigneRepository fitLigneRepository;
    private final TodoNettoyageMasLigneRepository nettoyageRepository;
    private final MasEvenementRepository masEvenementRepository;
    private final CommandeRepository commandeRepository;
    private final StockMouvementRepository stockMouvementRepository;
    private final TodoTacheRepository todoTacheRepository;
    private final ScheduledDigestMailer digestMailer;
    private final ScheduledJobSupport scheduledJobSupport;

    public ActivityReportPeriod configuredPeriod() {
        return ActivityReportPeriod.parse(
                appSettingsService.get(AppSettingsService.SCHED_ACTIVITY_REPORT_PERIOD, "WEEKLY"));
    }

    /**
     * Envoie le rapport de la dernière période close à chaque casino actif.
     */
    @Transactional
    public ActivityReportSendResponse sendLastClosedPeriod() {
        ActivityReportWindow window = ActivityReportWindow.lastClosed(
                configuredPeriod(), scheduledJobSupport.today());
        Map<Long, Casino> casinos = new LinkedHashMap<>();
        Map<Long, List<Atelier>> ateliersByCasino = new LinkedHashMap<>();
        for (Atelier atelier : atelierRepository.findAllActiveWithCasino()) {
            Casino casino = atelier.getCasino();
            if (casino == null || casino.getId() == null) {
                continue;
            }
            casinos.putIfAbsent(casino.getId(), casino);
            ateliersByCasino.computeIfAbsent(casino.getId(), id -> new ArrayList<>()).add(atelier);
        }
        int mails = 0;
        for (Map.Entry<Long, List<Atelier>> entry : ateliersByCasino.entrySet()) {
            Casino casino = casinos.get(entry.getKey());
            RenderedEmail email = renderCasino(casino, entry.getValue(), window);
            mails += digestMailer.sendToCasinoAdmins(JOB_KEY, window.key(), casino, email);
        }
        return ActivityReportSendResponse.builder()
                .periodKey(window.key())
                .periodLabel(window.label())
                .casinoCount(casinos.size())
                .mailCount(mails)
                .message(mails == 0
                        ? "Aucun e-mail envoyé (déjà transmis, messagerie inactive ou aucun destinataire)."
                        : mails + " e-mail(s) envoyé(s) pour " + window.label() + ".")
                .build();
    }

    RenderedEmail renderCasino(Casino casino, List<Atelier> ateliers, ActivityReportWindow window) {
        LocalDateTime from = window.from().atStartOfDay();
        LocalDateTime to = window.to().plusDays(1).atStartOfDay();
        List<String> interventions = new ArrayList<>();
        List<String> bons = new ArrayList<>();
        List<String> arrets = new ArrayList<>();
        List<String> visites = new ArrayList<>();
        List<String> fits = new ArrayList<>();
        List<String> nettoyages = new ArrayList<>();
        List<String> creations = new ArrayList<>();
        List<String> reserves = new ArrayList<>();
        List<String> ventes = new ArrayList<>();
        List<String> destructions = new ArrayList<>();
        List<String> remises = new ArrayList<>();
        List<String> commandes = new ArrayList<>();
        List<String> stocks = new ArrayList<>();
        List<String> todos = new ArrayList<>();

        for (Atelier atelier : ateliers) {
            String atelierNom = atelier.getNom();
            for (InterventionTechnique it : interventionTechniqueRepository.findByAtelierBetween(
                    atelier.getId(), from, to)) {
                interventions.add(line(atelierNom, it.getDateIntervention(),
                        "MAS " + masNumero(it),
                        it.getMotif(),
                        it.getTechnicienNom()));
            }
            for (Intervention bon : interventionRepository.findByAtelierBetween(atelier.getId(), from, to)) {
                String mas = bon.getMas() != null ? bon.getMas().getNumero() : bon.getMachineMas();
                bons.add(line(atelierNom, bon.getDateIntervention(),
                        bon.getNumero(),
                        mas == null ? null : "MAS " + mas,
                        bon.getMotif()));
            }
            for (ArretMaintenance arret : arretMaintenanceRepository.findByAtelierBetween(
                    atelier.getId(), from, to)) {
                String reprise = arret.getDateHeureReprise() == null
                        ? "toujours ouvert"
                        : "reprise " + arret.getDateHeureReprise().format(DATE_TIME);
                arrets.add(line(atelierNom, arret.getDateHeureArret(),
                        "MAS " + masNumero(arret),
                        arret.getMotifArret(),
                        reprise));
            }
            for (VisiteQuadritrimestrelle visite : visiteQuadriRepository.findByAtelierBetween(
                    atelier.getId(), window.from(), window.to())) {
                visites.add(atelierNom + " — " + visite.getDateVisite().format(DATE)
                        + " — " + name(visite.getSfm() == null ? null : visite.getSfm().getNom())
                        + " × " + name(visite.getMarque() == null ? null : visite.getMarque().getLabel()));
            }
            for (FitLigne fit : fitLigneRepository.findByAtelierBetween(
                    atelier.getId(), window.from(), window.to())) {
                String mas = fit.getFit() == null ? null : fit.getFit().getNumeroMachineCasino();
                fits.add(atelierNom + " — " + fit.getDateOperation().format(DATE)
                        + " — MAS " + dash(mas)
                        + " — " + dash(fit.getMotifNatureOperations()));
            }
            for (TodoNettoyageMasLigne nettoyage : nettoyageRepository.findCheckedByAtelierBetween(
                    atelier.getId(), from, to)) {
                nettoyages.add(line(atelierNom, nettoyage.getCocheAt(),
                        "MAS " + masNumero(nettoyage),
                        nettoyage.getCocheByDisplayName()));
            }
            for (MasEvenement event : masEvenementRepository.findByAtelierBetween(atelier.getId(), from, to)) {
                String row = line(atelierNom, event.getOccurredAt(),
                        "MAS " + dash(event.getMasNumero()),
                        event.getType() == null ? null : event.getType().label(),
                        event.getDetail());
                MasEvenementType type = event.getType();
                if (type == MasEvenementType.CREATION) {
                    creations.add(row);
                } else if (type == MasEvenementType.MISE_EN_RESERVE) {
                    reserves.add(row);
                } else if (type == MasEvenementType.VENTE) {
                    ventes.add(row);
                } else if (type == MasEvenementType.DESTRUCTION || type == MasEvenementType.BON_DESTRUCTION) {
                    destructions.add(row);
                } else if (type == MasEvenementType.REMISE_EN_SERVICE) {
                    remises.add(row);
                }
            }
            for (Commande commande : commandeRepository.findByAtelierBetween(atelier.getId(), from, to)) {
                commandes.addAll(commandeLines(atelierNom, commande, from, to));
            }
            for (StockMouvement mouvement : stockMouvementRepository.findByAtelierBetween(
                    atelier.getId(), from, to)) {
                stocks.add(line(atelierNom, mouvement.getCreatedAt(),
                        mouvement.getPieceNom(),
                        "stock " + mouvement.getStockAvant() + " → " + mouvement.getStockApres(),
                        mouvement.getSourceType()));
            }
            for (TodoTache todo : todoTacheRepository.findByAtelierBetween(atelier.getId(), from, to)) {
                if (todo.getCreatedAt() != null && !todo.getCreatedAt().isBefore(from) && todo.getCreatedAt().isBefore(to)) {
                    todos.add(line(atelierNom, todo.getCreatedAt(), "créée", todo.getTitre()));
                }
                if (todo.getCompletedAt() != null
                        && !todo.getCompletedAt().isBefore(from)
                        && todo.getCompletedAt().isBefore(to)) {
                    todos.add(line(atelierNom, todo.getCompletedAt(), "clôturée", todo.getTitre()));
                }
            }
        }

        List<ActivityReportEmail.Section> sections = List.of(
                section("Interventions techniques", interventions),
                section("Bons d'intervention", bons),
                section("Arrêts de maintenance", arrets),
                section("Visites quadritrimestrielles", visites),
                section("Inscriptions FIT", fits),
                section("Nettoyages", nettoyages),
                section("Créations de MAS", creations),
                section("Mises en réserve", reserves),
                section("Ventes", ventes),
                section("Destructions", destructions),
                section("Remises en service (recréations)", remises),
                section("Commandes", commandes),
                section("Mouvements de stock", stocks),
                section("Tâches", todos));
        return ActivityReportEmail.render(new ActivityReportEmail.Context(
                casino == null ? null : casino.getNom(),
                window.label(),
                window.period().label(),
                sections));
    }

    private static List<String> commandeLines(
            String atelierNom, Commande commande, LocalDateTime from, LocalDateTime to) {
        List<String> lines = new ArrayList<>();
        if (inWindow(commande.getDateDemande(), from, to)) {
            lines.add(line(atelierNom, commande.getDateDemande(),
                    "demande #" + commande.getId(), commande.getTechnicienNom(), commande.getStatus()));
        }
        if (inWindow(commande.getDateValidation(), from, to)) {
            lines.add(line(atelierNom, commande.getDateValidation(),
                    "validation #" + commande.getId(), commande.getStatus()));
        }
        if (inWindow(commande.getDateReception(), from, to)) {
            lines.add(line(atelierNom, commande.getDateReception(),
                    "réception #" + commande.getId(), commande.getStatus()));
        }
        return lines;
    }

    private static boolean inWindow(LocalDateTime value, LocalDateTime from, LocalDateTime to) {
        return value != null && !value.isBefore(from) && value.isBefore(to);
    }

    private static ActivityReportEmail.Section section(String title, List<String> lines) {
        return new ActivityReportEmail.Section(title, lines.size(), ActivityReportEmail.cap(lines, LINE_CAP));
    }

    private static String line(String atelier, LocalDateTime when, String... parts) {
        StringBuilder sb = new StringBuilder();
        sb.append(dash(atelier)).append(" — ").append(when == null ? "—" : when.format(DATE_TIME));
        for (String part : parts) {
            if (part != null && !part.isBlank()) {
                sb.append(" — ").append(part.trim());
            }
        }
        return sb.toString();
    }

    private static String masNumero(InterventionTechnique it) {
        return it.getMas() == null ? "—" : dash(it.getMas().getNumero());
    }

    private static String masNumero(ArretMaintenance arret) {
        return arret.getMas() == null ? "—" : dash(arret.getMas().getNumero());
    }

    private static String masNumero(TodoNettoyageMasLigne ligne) {
        return ligne.getMas() == null ? "—" : dash(ligne.getMas().getNumero());
    }

    private static String name(String value) {
        return dash(value);
    }

    private static String dash(String value) {
        return value == null || value.isBlank() ? "—" : value.trim();
    }
}
