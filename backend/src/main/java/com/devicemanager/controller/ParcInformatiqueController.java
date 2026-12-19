package com.devicemanager.controller;

import com.devicemanager.dto.ParcInformatiqueRequest;
import com.devicemanager.dto.ParcInformatiqueSummary;
import com.devicemanager.dto.ParcSectionDto;
import com.devicemanager.dto.ParcSectionRequest;
import com.devicemanager.service.ParcInformatiqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API des parcs informatiques casino (parallèle aux ateliers).
 */
@RestController
@RequestMapping("/api/parcs")
@RequiredArgsConstructor
public class ParcInformatiqueController {

    private final ParcInformatiqueService parcService;

    /** Parc du casino de l'atelier courant. */
    @GetMapping("/current")
    public ResponseEntity<ParcInformatiqueSummary> current() {
        return ResponseEntity.ok(parcService.current());
    }

    /** Liste des parcs du groupe. */
    @GetMapping
    public ResponseEntity<List<ParcInformatiqueSummary>> list(Authentication authentication) {
        return ResponseEntity.ok(parcService.listForUser(authentication.getName()));
    }

    /** Met à jour le parc (admin). */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParcInformatiqueSummary> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ParcInformatiqueRequest request) {
        return ResponseEntity.ok(parcService.update(authentication.getName(), id, request));
    }

    /** Crée une section dans le parc courant. */
    @PostMapping("/sections")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParcSectionDto> createSection(
            Authentication authentication,
            @Valid @RequestBody ParcSectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parcService.createSection(authentication.getName(), request));
    }

    /** Renomme une section. */
    @PutMapping("/sections/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParcSectionDto> updateSection(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ParcSectionRequest request) {
        return ResponseEntity.ok(parcService.updateSection(authentication.getName(), id, request));
    }

    /** Supprime une section vide. */
    @DeleteMapping("/sections/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSection(Authentication authentication, @PathVariable Long id) {
        parcService.deleteSection(authentication.getName(), id);
    }
}
