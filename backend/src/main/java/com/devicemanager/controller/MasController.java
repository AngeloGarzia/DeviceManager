package com.devicemanager.controller;

import com.devicemanager.dto.DenoRequest;
import com.devicemanager.dto.DenoResponse;
import com.devicemanager.dto.MarqueMasRequest;
import com.devicemanager.dto.MarqueMasResponse;
import com.devicemanager.dto.MasRequest;
import com.devicemanager.dto.MasResponse;
import com.devicemanager.dto.MasPublicAccessTokenResponse;
import com.devicemanager.dto.RegleJeuxMasLinkRequest;
import com.devicemanager.dto.RegleJeuxRequest;
import com.devicemanager.dto.RegleJeuxResponse;
import com.devicemanager.dto.AiRegleJeuxScanResponse;
import com.devicemanager.dto.RegleJeuxCompressionApplyResponse;
import com.devicemanager.dto.RegleJeuxCompressionScanResponse;
import com.devicemanager.service.MasService;
import com.devicemanager.service.RegleJeuxCompressionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Contrôleur REST des MAS (Machines À Sous) et marques associées.
 * <p>
 * Gère le référentiel MAS par atelier casino ; les opérations MAS sont filtrées
 * par l'atelier courant ({@code X-Atelier-Id}). Les marques sont partagées globalement.
 */
@RestController
@RequestMapping("/api/mas")
@RequiredArgsConstructor
public class MasController {

    private final MasService masService;
    private final RegleJeuxCompressionService regleJeuxCompressionService;

    /**
     * Liste les MAS de l'atelier courant, avec recherche optionnelle.
     *
     * @param q filtre textuel sur le numéro ou la marque
     * @return MAS de l'atelier actif
     */
    @GetMapping
    public ResponseEntity<List<MasResponse>> list(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(masService.findAll(q));
    }

    /**
     * Liste toutes les marques MAS disponibles (référentiel global).
     *
     * @return marques triées par libellé
     */
    @GetMapping("/marques")
    public ResponseEntity<List<MarqueMasResponse>> marques() {
        return ResponseEntity.ok(masService.listMarques());
    }

    /**
     * Crée une nouvelle marque MAS.
     *
     * @param request libellé de la marque
     * @return marque créée avec code généré
     * @throws org.springframework.web.server.ResponseStatusException {@code 409} si le libellé existe déjà
     */
    @PostMapping("/marques")
    public ResponseEntity<MarqueMasResponse> createMarque(@Valid @RequestBody MarqueMasRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masService.createMarque(request));
    }

    /**
     * Liste les dénominations MAS (référentiel global).
     */
    @GetMapping("/denos")
    public ResponseEntity<List<DenoResponse>> denos() {
        return ResponseEntity.ok(masService.listDenos());
    }

    /**
     * Crée une dénomination MAS.
     */
    @PostMapping("/denos")
    public ResponseEntity<DenoResponse> createDeno(@Valid @RequestBody DenoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masService.createDeno(request));
    }

    /**
     * Liste les règles de jeux (référentiel global avec PDF).
     */
    @GetMapping("/regles-jeux")
    public ResponseEntity<List<RegleJeuxResponse>> reglesJeux() {
        return ResponseEntity.ok(masService.listReglesJeux());
    }

    /**
     * Crée une règle de jeux avec son document PDF.
     */
    @PostMapping(value = "/regles-jeux", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegleJeuxResponse> createRegleJeux(
            @RequestParam("label") String label,
            @RequestParam(value = "description", required = false) String description,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(masService.createRegleJeux(label, description, file));
    }

    /**
     * Analyse un PDF de règle de jeux (IA) pour proposer libellé et description.
     */
    @PostMapping(value = "/regles-jeux/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AiRegleJeuxScanResponse> analyzeRegleJeux(
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(masService.analyzeRegleJeuxPdf(file));
    }

    /**
     * Scanne chaque règle et indique si son PDF peut être compressé.
     */
    @PostMapping("/regles-jeux/compression-scan")
    public ResponseEntity<RegleJeuxCompressionScanResponse> scanRegleJeuxCompression() {
        return ResponseEntity.ok(regleJeuxCompressionService.scan());
    }

    /**
     * Compresse et réenregistre les PDF de règles pour lesquels un gain a été confirmé.
     */
    @PostMapping("/regles-jeux/compression")
    public ResponseEntity<RegleJeuxCompressionApplyResponse> compressRegleJeuxDocuments() {
        return ResponseEntity.ok(regleJeuxCompressionService.compressEligible());
    }

    /**
     * Retourne une règle de jeux par identifiant.
     */
    @GetMapping("/regles-jeux/{id}")
    public ResponseEntity<RegleJeuxResponse> getRegleJeux(@PathVariable Long id) {
        return ResponseEntity.ok(masService.findRegleJeuxById(id));
    }

    /**
     * Met à jour le libellé / la description d'une règle de jeux.
     */
    @PutMapping("/regles-jeux/{id}")
    public ResponseEntity<RegleJeuxResponse> updateRegleJeux(
            @PathVariable Long id,
            @Valid @RequestBody RegleJeuxRequest request) {
        return ResponseEntity.ok(masService.updateRegleJeux(id, request));
    }

    /**
     * Rattache une ou plusieurs MAS de l'atelier courant à une règle de jeux.
     */
    @PutMapping("/regles-jeux/{id}/mas")
    public ResponseEntity<RegleJeuxResponse> linkMasToRegleJeux(
            @PathVariable Long id,
            @RequestBody RegleJeuxMasLinkRequest request) {
        return ResponseEntity.ok(masService.linkMasToRegleJeux(id, request));
    }

    /**
     * Remplace le PDF d'une règle de jeux.
     */
    @PostMapping(value = "/regles-jeux/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegleJeuxResponse> replaceRegleJeuxDocument(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(masService.replaceRegleJeuxDocument(id, file));
    }

    /**
     * Télécharge / affiche le PDF d'une règle de jeux (évite les URL R2 cassées NoSuchKey).
     */
    @GetMapping("/regles-jeux/{id}/file")
    public ResponseEntity<byte[]> downloadRegleJeuxFile(@PathVariable Long id) {
        return masService.downloadRegleJeuxPdf(id);
    }

    /**
     * Supprime une règle de jeux non rattachée à une MAS.
     */
    @DeleteMapping("/regles-jeux/{id}")
    public ResponseEntity<Void> deleteRegleJeux(@PathVariable Long id) {
        masService.deleteRegleJeux(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Retourne une MAS par identifiant dans l'atelier courant.
     *
     * @param id identifiant de la MAS
     * @return fiche MAS
     * @throws org.springframework.web.server.ResponseStatusException {@code 404} si introuvable
     */
    @GetMapping("/{id}")
    public ResponseEntity<MasResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(masService.findById(id));
    }

    /**
     * Garantit un jeton public pour le QR règles de jeux (crée s'il n'existe pas).
     */
    @PostMapping("/{id}/public-access-token")
    public ResponseEntity<MasPublicAccessTokenResponse> ensurePublicAccessToken(@PathVariable Long id) {
        return ResponseEntity.ok(masService.ensurePublicAccessToken(id));
    }

    /**
     * Régénère le jeton public (invalide les QR déjà diffusés).
     */
    @PostMapping("/{id}/public-access-token/rotate")
    public ResponseEntity<MasPublicAccessTokenResponse> rotatePublicAccessToken(@PathVariable Long id) {
        return ResponseEntity.ok(masService.rotatePublicAccessToken(id));
    }

    /**
     * Crée une MAS dans l'atelier courant.
     *
     * @param request numéro, marque et statut d'utilisation
     * @return MAS créée
     * @throws org.springframework.web.server.ResponseStatusException {@code 409} si le numéro existe déjà
     */
    @PostMapping
    public ResponseEntity<MasResponse> create(@Valid @RequestBody MasRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masService.create(request));
    }

    /**
     * Met à jour une MAS de l'atelier courant.
     *
     * @param id identifiant de la MAS
     * @param request données mises à jour
     * @return MAS modifiée
     * @throws org.springframework.web.server.ResponseStatusException {@code 404} si introuvable ;
     *         {@code 409} en cas de conflit de numéro
     */
    @PutMapping("/{id}")
    public ResponseEntity<MasResponse> update(@PathVariable Long id, @Valid @RequestBody MasRequest request) {
        return ResponseEntity.ok(masService.update(id, request));
    }

    /**
     * Associe un bon de destruction (PDF ou image) à une MAS au statut {@code DETRUITE}.
     */
    @PostMapping(value = "/{id}/bon-destruction", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MasResponse> attachBonDestruction(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(masService.attachBonDestruction(id, file));
    }

    /**
     * Refusé : une MAS ne se supprime pas, elle change de statut.
     *
     * @param id identifiant de la MAS
     * @throws org.springframework.web.server.ResponseStatusException {@code 405}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        masService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
