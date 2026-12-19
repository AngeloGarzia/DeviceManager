package com.devicemanager.service;

import com.devicemanager.dto.AtelierResponsableDto;
import com.devicemanager.dto.ParcInformatiqueRequest;
import com.devicemanager.dto.ParcInformatiqueSummary;
import com.devicemanager.dto.ParcSectionDto;
import com.devicemanager.dto.ParcSectionRequest;
import com.devicemanager.dto.coordonnees.AdressePostaleDto;
import com.devicemanager.dto.coordonnees.CoordonneesDto;
import com.devicemanager.dto.coordonnees.EmailCoordDto;
import com.devicemanager.dto.coordonnees.ReseauSocialDto;
import com.devicemanager.dto.coordonnees.TelephoneCoordDto;
import com.devicemanager.entity.Atelier;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.ParcSection;
import com.devicemanager.entity.User;
import com.devicemanager.entity.coordonnees.AdressePostale;
import com.devicemanager.entity.coordonnees.Coordonnees;
import com.devicemanager.entity.coordonnees.EmailCoord;
import com.devicemanager.entity.coordonnees.ReseauSocial;
import com.devicemanager.entity.coordonnees.TelephoneCoord;
import com.devicemanager.entity.coordonnees.TypeReseauSocial;
import com.devicemanager.repository.MachineInformatiqueRepository;
import com.devicemanager.repository.ParcInformatiqueRepository;
import com.devicemanager.repository.ParcSectionRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.Roles;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Parcs informatiques casino : un parc par casino, sections, responsables et coordonnées.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ParcInformatiqueService {

    private final ParcInformatiqueRepository parcRepository;
    private final ParcSectionRepository sectionRepository;
    private final MachineInformatiqueRepository machineRepository;
    private final UserRepository userRepository;
    private final AtelierService atelierService;

    /**
     * Crée le parc 1-1 d'un casino s'il n'existe pas encore.
     *
     * @param casino casino parent
     * @return parc persisté
     */
    @Transactional
    public ParcInformatique ensureForCasino(Casino casino) {
        return parcRepository.findByCasinoId(casino.getId()).orElseGet(() -> {
            ParcInformatique created = parcRepository.saveAndFlush(ParcInformatique.builder()
                    .nom("Parc informatique — " + casino.getNom())
                    .casino(casino)
                    .utilise(casino.isUtilise())
                    .build());
            log.info("Création en base — Parc informatique id={} casino={}", created.getId(), casino.getNom());
            return created;
        });
    }

    /**
     * Parc du casino de l'atelier courant.
     *
     * @return résumé du parc
     */
    @Transactional
    public ParcInformatiqueSummary current() {
        Atelier atelier = atelierService.requireCurrentAtelier();
        ParcInformatique parc = ensureForCasino(atelier.getCasino());
        return toSummary(parcRepository.findByCasinoIdWithCasino(atelier.getCasino().getId()).orElse(parc));
    }

    /**
     * Liste les parcs du groupe de l'utilisateur.
     *
     * @param username utilisateur
     * @return parcs
     */
    @Transactional
    public List<ParcInformatiqueSummary> listForUser(String username) {
        User user = requireUser(username);
        if (user.getGroupe() == null) {
            return List.of();
        }
        return parcRepository.findAllByGroupeId(user.getGroupe().getId()).stream()
                .filter(p -> Roles.isAdminLike(user.getRole()) || p.isUtilise())
                .map(this::toSummary)
                .toList();
    }

    /**
     * Met à jour le parc (admin).
     *
     * @param username admin
     * @param id parc
     * @param request données
     * @return parc mis à jour
     */
    @Transactional
    public ParcInformatiqueSummary update(String username, Long id, ParcInformatiqueRequest request) {
        User user = requireUser(username);
        requireAdmin(user);
        ParcInformatique parc = requireParcInGroupe(user, id);
        parc.setNom(normalizeNom(request.getNom()));
        if (request.getUtilise() != null) {
            parc.setUtilise(request.getUtilise());
        }
        applyCoordonnees(parc, request);
        applyResponsables(parc, user, request.getResponsableIds());
        ParcInformatique saved = parcRepository.saveAndFlush(parc);
        log.info("Modification en base — Parc informatique id={} nom={} par={}", saved.getId(), saved.getNom(), username);
        return toSummary(saved);
    }

    /**
     * Crée une section.
     *
     * @param username utilisateur
     * @param request nom
     * @return section
     */
    @Transactional
    public ParcSectionDto createSection(String username, ParcSectionRequest request) {
        User user = requireUser(username);
        requireAdmin(user);
        ParcInformatique parc = requireCurrentParc(user);
        String nom = normalizeNom(request.getNom());
        if (sectionRepository.existsByParcIdAndNomIgnoreCase(parc.getId(), nom)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette section existe déjà dans le parc.");
        }
        ParcSection saved = sectionRepository.saveAndFlush(ParcSection.builder().parc(parc).nom(nom).build());
        return toSectionDto(saved);
    }

    /**
     * Renomme une section.
     *
     * @param username utilisateur
     * @param sectionId section
     * @param request nom
     * @return section
     */
    @Transactional
    public ParcSectionDto updateSection(String username, Long sectionId, ParcSectionRequest request) {
        User user = requireUser(username);
        requireAdmin(user);
        ParcInformatique parc = requireCurrentParc(user);
        ParcSection section = sectionRepository.findByIdAndParcId(sectionId, parc.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section introuvable"));
        String nom = normalizeNom(request.getNom());
        if (sectionRepository.existsByParcIdAndNomIgnoreCaseAndIdNot(parc.getId(), nom, sectionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette section existe déjà dans le parc.");
        }
        section.setNom(nom);
        return toSectionDto(sectionRepository.saveAndFlush(section));
    }

    /**
     * Supprime une section vide.
     *
     * @param username utilisateur
     * @param sectionId section
     */
    @Transactional
    public void deleteSection(String username, Long sectionId) {
        User user = requireUser(username);
        requireAdmin(user);
        ParcInformatique parc = requireCurrentParc(user);
        ParcSection section = sectionRepository.findByIdAndParcId(sectionId, parc.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section introuvable"));
        if (machineRepository.countBySectionId(sectionId) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer : des machines sont encore dans cette section.");
        }
        sectionRepository.delete(section);
    }

    /**
     * Parc courant (casino de l'atelier sélectionné), créé si besoin.
     *
     * @param user utilisateur
     * @return parc
     */
    @Transactional
    public ParcInformatique requireCurrentParc(User user) {
        Atelier atelier = atelierService.requireCurrentAtelier();
        Casino casino = atelier.getCasino();
        if (user.getGroupe() == null || casino.getGroupe() == null
                || !user.getGroupe().getId().equals(casino.getGroupe().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Parc hors du groupe.");
        }
        return ensureForCasino(casino);
    }

    ParcInformatiqueSummary toSummary(ParcInformatique parc) {
        Hibernate.initialize(parc.getResponsables());
        Hibernate.initialize(parc.getCoordonnees());
        Casino casino = parc.getCasino();
        List<ParcSectionDto> sections = parc.getId() == null
                ? List.of()
                : sectionRepository.findByParcIdOrderByNomAsc(parc.getId()).stream()
                        .map(this::toSectionDto)
                        .toList();
        return ParcInformatiqueSummary.builder()
                .id(parc.getId())
                .nom(parc.getNom())
                .casinoId(casino != null ? casino.getId() : null)
                .casinoNom(casino != null ? casino.getNom() : "")
                .groupeId(casino != null && casino.getGroupe() != null ? casino.getGroupe().getId() : null)
                .groupeNom(casino != null && casino.getGroupe() != null ? casino.getGroupe().getNom() : "")
                .label((casino != null ? casino.getNom() + " — " : "") + parc.getNom())
                .coordonnees(toCoordonneesDto(parc.getCoordonnees()))
                .responsables(parc.getResponsables() == null ? List.of()
                        : parc.getResponsables().stream().map(this::toResponsableDto).toList())
                .sections(sections)
                .utilise(parc.isUtilise())
                .machineCount(parc.getId() == null ? 0 : machineRepository.countByParcId(parc.getId()))
                .build();
    }

    private ParcSectionDto toSectionDto(ParcSection section) {
        return ParcSectionDto.builder()
                .id(section.getId())
                .nom(section.getNom())
                .machineCount(section.getId() == null ? 0 : machineRepository.countBySectionId(section.getId()))
                .build();
    }

    private ParcInformatique requireParcInGroupe(User user, Long id) {
        ParcInformatique parc = parcRepository.findByIdWithCasino(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parc introuvable"));
        if (user.getGroupe() == null || parc.getCasino() == null || parc.getCasino().getGroupe() == null
                || !user.getGroupe().getId().equals(parc.getCasino().getGroupe().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Parc hors du groupe.");
        }
        return parc;
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    private static void requireAdmin(User user) {
        if (!Roles.isAdminLike(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action réservée aux administrateurs.");
        }
    }

    private static String normalizeNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom est obligatoire.");
        }
        return nom.trim();
    }

    private void applyResponsables(ParcInformatique parc, User actor, List<Long> responsableIds) {
        Set<User> next = new HashSet<>();
        if (responsableIds != null && !responsableIds.isEmpty()) {
            List<Long> ids = responsableIds.stream().filter(Objects::nonNull).distinct().toList();
            if (!ids.isEmpty()) {
                List<User> users = userRepository.findAllByIdInWithGroupe(ids);
                if (users.size() != ids.size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Responsable introuvable");
                }
                for (User candidate : users) {
                    if (candidate.getGroupe() == null || actor.getGroupe() == null
                            || !candidate.getGroupe().getId().equals(actor.getGroupe().getId())) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Responsable hors du groupe du parc");
                    }
                    next.add(candidate);
                }
            }
        }
        if (parc.getResponsables() == null) {
            parc.setResponsables(next);
        } else {
            parc.getResponsables().clear();
            parc.getResponsables().addAll(next);
        }
    }

    private void applyCoordonnees(ParcInformatique parc, ParcInformatiqueRequest request) {
        Coordonnees coord = parc.getCoordonnees();
        if (coord == null) {
            coord = Coordonnees.builder()
                    .adresse(new AdressePostale())
                    .emails(new ArrayList<>())
                    .telephones(new ArrayList<>())
                    .reseauxSociaux(new ArrayList<>())
                    .build();
            parc.setCoordonnees(coord);
        }
        AdressePostaleDto adresseDto = request.getAdresse();
        AdressePostale adresse = coord.getAdresse() != null ? coord.getAdresse() : new AdressePostale();
        if (adresseDto != null) {
            adresse.setLigne1(trimToNull(adresseDto.getLigne1()));
            adresse.setLigne2(trimToNull(adresseDto.getLigne2()));
            adresse.setCodePostal(trimToNull(adresseDto.getCodePostal()));
            adresse.setVille(trimToNull(adresseDto.getVille()));
            adresse.setPays(trimToNull(adresseDto.getPays()));
        }
        coord.setAdresse(adresse);
        coord.clearEmails();
        List<EmailCoordDto> emails = request.getEmails() == null ? List.of() : request.getEmails();
        boolean anyPrincipalEmail = emails.stream().anyMatch(e -> e != null && e.isPrincipal() && hasText(e.getValeur()));
        int emailIndex = 0;
        for (EmailCoordDto dto : emails) {
            if (dto == null || !hasText(dto.getValeur())) {
                continue;
            }
            boolean principal = dto.isPrincipal() || (!anyPrincipalEmail && emailIndex == 0);
            coord.addEmail(EmailCoord.builder().valeur(dto.getValeur().trim()).principal(principal).build());
            emailIndex++;
        }
        coord.clearTelephones();
        List<TelephoneCoordDto> telephones = request.getTelephones() == null ? List.of() : request.getTelephones();
        boolean anyPrincipalTel = telephones.stream()
                .anyMatch(t -> t != null && t.isPrincipal() && hasText(t.getValeur()));
        int telIndex = 0;
        for (TelephoneCoordDto dto : telephones) {
            if (dto == null || !hasText(dto.getValeur())) {
                continue;
            }
            boolean principal = dto.isPrincipal() || (!anyPrincipalTel && telIndex == 0);
            coord.addTelephone(TelephoneCoord.builder()
                    .valeur(dto.getValeur().trim())
                    .label(trimToNull(dto.getLabel()))
                    .principal(principal)
                    .build());
            telIndex++;
        }
        coord.clearReseauxSociaux();
        List<ReseauSocialDto> reseaux = request.getReseauxSociaux() == null ? List.of() : request.getReseauxSociaux();
        for (ReseauSocialDto dto : reseaux) {
            if (dto == null || !hasText(dto.getUrl())) {
                continue;
            }
            TypeReseauSocial type = dto.getType() != null ? dto.getType() : TypeReseauSocial.AUTRE;
            coord.addReseauSocial(ReseauSocial.builder().type(type).url(dto.getUrl().trim()).build());
        }
    }

    private CoordonneesDto toCoordonneesDto(Coordonnees coord) {
        if (coord == null) {
            return null;
        }
        Hibernate.initialize(coord.getEmails());
        Hibernate.initialize(coord.getTelephones());
        Hibernate.initialize(coord.getReseauxSociaux());
        AdressePostale adresse = coord.getAdresse();
        return CoordonneesDto.builder()
                .id(coord.getId())
                .adresse(adresse == null ? null : AdressePostaleDto.builder()
                        .ligne1(adresse.getLigne1())
                        .ligne2(adresse.getLigne2())
                        .codePostal(adresse.getCodePostal())
                        .ville(adresse.getVille())
                        .pays(adresse.getPays())
                        .build())
                .emails(coord.getEmails() == null ? List.of() : coord.getEmails().stream()
                        .map(e -> {
                            EmailCoordDto dto = new EmailCoordDto();
                            dto.setId(e.getId());
                            dto.setValeur(e.getValeur());
                            dto.setPrincipal(e.isPrincipal());
                            return dto;
                        })
                        .toList())
                .telephones(coord.getTelephones() == null ? List.of() : coord.getTelephones().stream()
                        .map(t -> {
                            TelephoneCoordDto dto = new TelephoneCoordDto();
                            dto.setId(t.getId());
                            dto.setValeur(t.getValeur());
                            dto.setLabel(t.getLabel());
                            dto.setPrincipal(t.isPrincipal());
                            return dto;
                        })
                        .toList())
                .reseauxSociaux(coord.getReseauxSociaux() == null ? List.of() : coord.getReseauxSociaux().stream()
                        .map(r -> {
                            ReseauSocialDto dto = new ReseauSocialDto();
                            dto.setId(r.getId());
                            dto.setType(r.getType());
                            dto.setUrl(r.getUrl());
                            return dto;
                        })
                        .toList())
                .build();
    }

    private AtelierResponsableDto toResponsableDto(User user) {
        return AtelierResponsableDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .build();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
