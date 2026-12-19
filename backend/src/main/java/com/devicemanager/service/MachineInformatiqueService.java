package com.devicemanager.service;

import com.devicemanager.dto.MachineIdentifiantDto;
import com.devicemanager.dto.MachineInformatiqueRequest;
import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.entity.MachineIdentifiant;
import com.devicemanager.entity.MachineInformatique;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.ParcSection;
import com.devicemanager.entity.User;
import com.devicemanager.repository.MachineInformatiqueRepository;
import com.devicemanager.repository.ParcSectionRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.Roles;
import com.devicemanager.security.SecretCrypto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * CRUD des machines du parc informatique du casino courant.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class MachineInformatiqueService {

    private static final Set<String> STATUTS = Set.of("EN_SERVICE", "STOCK", "HS", "REFORME");
    private static final Set<String> TYPES_COMPTE = Set.of(
            "SESSION_WINDOWS", "ADMIN_LOCAL", "BIOS", "BITLOCKER", "WIFI", "AUTRE");

    private final MachineInformatiqueRepository machineRepository;
    private final ParcSectionRepository sectionRepository;
    private final UserRepository userRepository;
    private final ParcInformatiqueService parcService;
    private final SecretCrypto secretCrypto;

    /**
     * Liste les machines du parc courant.
     *
     * @param username utilisateur
     * @param q filtre
     * @param sectionId section optionnelle
     * @return machines
     */
    @Transactional
    public List<MachineInformatiqueResponse> list(String username, String q, Long sectionId) {
        User user = requireUser(username);
        ParcInformatique parc = parcService.requireCurrentParc(user);
        String needle = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return machineRepository.findAllByParcId(parc.getId()).stream()
                .filter(m -> sectionId == null || (m.getSection() != null && sectionId.equals(m.getSection().getId())))
                .filter(m -> needle.isEmpty() || matches(m, needle))
                .map(machine -> toResponse(machine, false))
                .toList();
    }

    /**
     * Détail d'une machine du parc courant.
     *
     * @param username utilisateur
     * @param id machine
     * @return machine
     */
    @Transactional
    public MachineInformatiqueResponse get(String username, Long id) {
        User user = requireUser(username);
        return toResponse(requireMachine(user, id), Roles.isSuperAdmin(user.getRole()));
    }

    /**
     * Liste lecture seule des machines d'un parc, sans mot de passe.
     *
     * @param parc parc
     * @param q filtre
     * @param sectionId section optionnelle
     * @return machines
     */
    @Transactional
    public List<MachineInformatiqueResponse> listForParc(ParcInformatique parc, String q, Long sectionId) {
        String needle = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return machineRepository.findAllByParcId(parc.getId()).stream()
                .filter(m -> sectionId == null || (m.getSection() != null && sectionId.equals(m.getSection().getId())))
                .filter(m -> needle.isEmpty() || matches(m, needle))
                .map(machine -> withoutSecrets(toResponse(machine, false)))
                .toList();
    }

    /**
     * Détail lecture seule d'une machine d'un parc, sans mot de passe.
     *
     * @param parc parc
     * @param id machine
     * @return machine
     */
    @Transactional
    public MachineInformatiqueResponse getForParc(ParcInformatique parc, Long id) {
        MachineInformatique machine = machineRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Machine introuvable"));
        if (machine.getParc() == null || !parc.getId().equals(machine.getParc().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Machine introuvable");
        }
        return withoutSecrets(toResponse(machine, false));
    }

    /**
     * Crée une machine dans le parc courant.
     *
     * @param username utilisateur
     * @param request données
     * @return machine créée
     */
    @Transactional
    public MachineInformatiqueResponse create(String username, MachineInformatiqueRequest request) {
        User user = requireUser(username);
        ParcInformatique parc = parcService.requireCurrentParc(user);
        String nom = normalizeNom(request.getNom());
        if (machineRepository.existsByParcIdAndNomIgnoreCase(parc.getId(), nom)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une machine porte déjà ce nom dans ce parc.");
        }
        MachineInformatique machine = new MachineInformatique();
        machine.setParc(parc);
        apply(machine, request, nom, user);
        MachineInformatique saved = machineRepository.saveAndFlush(machine);
        log.info("Création en base — Machine informatique id={} nom={} parc={} par={}",
                saved.getId(), saved.getNom(), parc.getId(), username);
        return toResponse(saved, Roles.isSuperAdmin(user.getRole()));
    }

    /**
     * Met à jour une machine.
     *
     * @param username utilisateur
     * @param id machine
     * @param request données
     * @return machine
     */
    @Transactional
    public MachineInformatiqueResponse update(String username, Long id, MachineInformatiqueRequest request) {
        User user = requireUser(username);
        MachineInformatique machine = requireMachine(user, id);
        String nom = normalizeNom(request.getNom());
        if (machineRepository.existsByParcIdAndNomIgnoreCaseAndIdNot(machine.getParc().getId(), nom, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une machine porte déjà ce nom dans ce parc.");
        }
        apply(machine, request, nom, user);
        MachineInformatique saved = machineRepository.saveAndFlush(machine);
        log.info("Modification en base — Machine informatique id={} nom={} par={}", saved.getId(), saved.getNom(), username);
        return toResponse(saved, Roles.isSuperAdmin(user.getRole()));
    }

    /**
     * Supprime une machine.
     *
     * @param username utilisateur
     * @param id machine
     */
    @Transactional
    public void delete(String username, Long id) {
        MachineInformatique machine = requireMachine(requireUser(username), id);
        machineRepository.delete(machine);
        log.info("Suppression en base — Machine informatique id={} nom={} par={}", id, machine.getNom(), username);
    }

    private void apply(MachineInformatique machine, MachineInformatiqueRequest request, String nom, User user) {
        machine.setNom(nom);
        machine.setSection(resolveSection(machine.getParc(), request.getSectionId()));
        machine.setNomAppareil(trimToNull(request.getNomAppareil()));
        machine.setFabricant(trimToNull(request.getFabricant()));
        machine.setModele(trimToNull(request.getModele()));
        machine.setNumeroSerie(trimToNull(request.getNumeroSerie()));
        machine.setTypeSysteme(trimToNull(request.getTypeSysteme()));
        machine.setStyletTactile(trimToNull(request.getStyletTactile()));
        machine.setOsNom(trimToNull(request.getOsNom()));
        machine.setOsVersion(trimToNull(request.getOsVersion()));
        machine.setOsEdition(trimToNull(request.getOsEdition()));
        machine.setOsBuild(trimToNull(request.getOsBuild()));
        machine.setOsArchitecture(trimToNull(request.getOsArchitecture()));
        machine.setDateInstallationOs(trimToNull(request.getDateInstallationOs()));
        machine.setProductId(trimToNull(request.getProductId()));
        machine.setProprietaireEnregistre(trimToNull(request.getProprietaireEnregistre()));
        machine.setOrganisationEnregistree(trimToNull(request.getOrganisationEnregistree()));
        machine.setProcesseur(trimToNull(request.getProcesseur()));
        machine.setRamInstallee(trimToNull(request.getRamInstallee()));
        machine.setRamUtilisable(trimToNull(request.getRamUtilisable()));
        machine.setCarteMereFabricant(trimToNull(request.getCarteMereFabricant()));
        machine.setCarteMereProduit(trimToNull(request.getCarteMereProduit()));
        machine.setBiosVersion(trimToNull(request.getBiosVersion()));
        machine.setBiosDate(trimToNull(request.getBiosDate()));
        machine.setBiosMode(trimToNull(request.getBiosMode()));
        machine.setGpu(trimToNull(request.getGpu()));
        machine.setDisques(trimToNull(request.getDisques()));
        machine.setDomaineGroupe(trimToNull(request.getDomaineGroupe()));
        machine.setAdressesMac(trimToNull(request.getAdressesMac()));
        machine.setAdressesIp(trimToNull(request.getAdressesIp()));
        machine.setUtilisateurPrincipal(trimToNull(request.getUtilisateurPrincipal()));
        machine.setSecureBoot(trimToNull(request.getSecureBoot()));
        machine.setBitlocker(trimToNull(request.getBitlocker()));
        machine.setAntivirus(trimToNull(request.getAntivirus()));
        machine.setStatut(normalizeStatut(request.getStatut()));
        machine.setNotes(trimToNull(request.getNotes()));
        replaceIdentifiants(machine, request.getIdentifiants(), Roles.isSuperAdmin(user.getRole()));
    }

    private void replaceIdentifiants(
            MachineInformatique machine, List<MachineIdentifiantDto> dtos, boolean superAdmin) {
        Map<Long, String> existingSecrets = new HashMap<>();
        if (machine.getIdentifiants() != null) {
            for (MachineIdentifiant existing : machine.getIdentifiants()) {
                if (existing.getId() != null) {
                    existingSecrets.put(existing.getId(), existing.getMotDePasseChiffre());
                }
            }
        }
        if (machine.getIdentifiants() == null) {
            machine.setIdentifiants(new ArrayList<>());
        } else {
            machine.getIdentifiants().clear();
        }
        if (dtos == null) {
            return;
        }
        for (MachineIdentifiantDto dto : dtos) {
            if (dto == null) {
                continue;
            }
            boolean empty = !hasText(dto.getIdentifiant()) && !hasText(dto.getMotDePasse()) && !hasText(dto.getCommentaire());
            if (empty) {
                continue;
            }
            if (!superAdmin && hasText(dto.getMotDePasse())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Seul un super-administrateur peut enregistrer un mot de passe machine.");
            }
            String type = dto.getTypeCompte() == null ? "AUTRE" : dto.getTypeCompte().trim().toUpperCase(Locale.ROOT);
            if (!TYPES_COMPTE.contains(type)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de compte invalide.");
            }
            machine.getIdentifiants().add(MachineIdentifiant.builder()
                    .machine(machine)
                    .typeCompte(type)
                    .identifiant(trimToNull(dto.getIdentifiant()))
                    .motDePasseChiffre(passwordCipher(dto, superAdmin, existingSecrets))
                    .commentaire(trimToNull(dto.getCommentaire()))
                    .build());
        }
    }

    private String passwordCipher(
            MachineIdentifiantDto dto, boolean superAdmin, Map<Long, String> existingSecrets) {
        if (superAdmin) {
            return secretCrypto.encrypt(dto.getMotDePasse());
        }
        if (dto.getId() == null) {
            return null;
        }
        if (!existingSecrets.containsKey(dto.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant machine inconnu.");
        }
        return existingSecrets.get(dto.getId());
    }

    private ParcSection resolveSection(ParcInformatique parc, Long sectionId) {
        if (sectionId == null) {
            return null;
        }
        return sectionRepository.findByIdAndParcId(sectionId, parc.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La section n'appartient pas à ce parc."));
    }

    private MachineInformatique requireMachine(User user, Long id) {
        ParcInformatique parc = parcService.requireCurrentParc(user);
        MachineInformatique machine = machineRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Machine introuvable"));
        if (machine.getParc() == null || !parc.getId().equals(machine.getParc().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Machine hors du parc courant.");
        }
        return machine;
    }

    private MachineInformatiqueResponse toResponse(MachineInformatique m, boolean revealPasswords) {
        Hibernate.initialize(m.getIdentifiants());
        Hibernate.initialize(m.getSection());
        return MachineInformatiqueResponse.builder()
                .id(m.getId())
                .parcId(m.getParc() != null ? m.getParc().getId() : null)
                .sectionId(m.getSection() != null ? m.getSection().getId() : null)
                .sectionNom(m.getSection() != null ? m.getSection().getNom() : null)
                .nom(m.getNom())
                .nomAppareil(m.getNomAppareil())
                .fabricant(m.getFabricant())
                .modele(m.getModele())
                .numeroSerie(m.getNumeroSerie())
                .typeSysteme(m.getTypeSysteme())
                .styletTactile(m.getStyletTactile())
                .osNom(m.getOsNom())
                .osVersion(m.getOsVersion())
                .osEdition(m.getOsEdition())
                .osBuild(m.getOsBuild())
                .osArchitecture(m.getOsArchitecture())
                .dateInstallationOs(m.getDateInstallationOs())
                .productId(m.getProductId())
                .proprietaireEnregistre(m.getProprietaireEnregistre())
                .organisationEnregistree(m.getOrganisationEnregistree())
                .processeur(m.getProcesseur())
                .ramInstallee(m.getRamInstallee())
                .ramUtilisable(m.getRamUtilisable())
                .carteMereFabricant(m.getCarteMereFabricant())
                .carteMereProduit(m.getCarteMereProduit())
                .biosVersion(m.getBiosVersion())
                .biosDate(m.getBiosDate())
                .biosMode(m.getBiosMode())
                .gpu(m.getGpu())
                .disques(m.getDisques())
                .domaineGroupe(m.getDomaineGroupe())
                .adressesMac(m.getAdressesMac())
                .adressesIp(m.getAdressesIp())
                .utilisateurPrincipal(m.getUtilisateurPrincipal())
                .secureBoot(m.getSecureBoot())
                .bitlocker(m.getBitlocker())
                .antivirus(m.getAntivirus())
                .statut(m.getStatut())
                .notes(m.getNotes())
                .identifiants(m.getIdentifiants() == null ? List.of() : m.getIdentifiants().stream()
                        .map(i -> MachineIdentifiantDto.builder()
                                .id(i.getId())
                                .typeCompte(i.getTypeCompte())
                                .identifiant(i.getIdentifiant())
                                .motDePasse(revealPasswords ? secretCrypto.decrypt(i.getMotDePasseChiffre()) : null)
                                .motDePasseDefini(i.getMotDePasseChiffre() != null && !i.getMotDePasseChiffre().isBlank())
                                .commentaire(i.getCommentaire())
                                .build())
                        .toList())
                .build();
    }

    private static MachineInformatiqueResponse withoutSecrets(MachineInformatiqueResponse response) {
        if (response.getIdentifiants() != null) {
            response.getIdentifiants().forEach(identifiant -> {
                identifiant.setMotDePasse(null);
                identifiant.setMotDePasseDefini(null);
            });
        }
        return response;
    }

    private static boolean matches(MachineInformatique m, String needle) {
        return contains(m.getNom(), needle)
                || contains(m.getNomAppareil(), needle)
                || contains(m.getNumeroSerie(), needle)
                || contains(m.getFabricant(), needle)
                || contains(m.getModele(), needle)
                || contains(m.getOsNom(), needle)
                || (m.getSection() != null && contains(m.getSection().getNom(), needle));
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    private static String normalizeNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom de la machine est obligatoire.");
        }
        return nom.trim();
    }

    private static String normalizeStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return "EN_SERVICE";
        }
        String value = statut.trim().toUpperCase(Locale.ROOT);
        if (!STATUTS.contains(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut machine invalide.");
        }
        return value;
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
