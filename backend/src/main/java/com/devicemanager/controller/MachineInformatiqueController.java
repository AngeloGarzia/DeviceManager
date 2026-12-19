package com.devicemanager.controller;

import com.devicemanager.dto.MachineInformatiqueRequest;
import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.service.MachineInformatiqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API des machines du parc informatique du casino courant.
 */
@RestController
@RequestMapping("/api/machines-info")
@RequiredArgsConstructor
public class MachineInformatiqueController {

    private final MachineInformatiqueService machineService;

    /** Liste / recherche. */
    @GetMapping
    public ResponseEntity<List<MachineInformatiqueResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long sectionId) {
        return ResponseEntity.ok(machineService.list(authentication.getName(), q, sectionId));
    }

    /** Détail. Les mots de passe ne sont renvoyés qu'au super-administrateur. */
    @GetMapping("/{id}")
    public ResponseEntity<MachineInformatiqueResponse> get(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(machineService.get(authentication.getName(), id));
    }

    /** Création. */
    @PostMapping
    public ResponseEntity<MachineInformatiqueResponse> create(
            Authentication authentication,
            @Valid @RequestBody MachineInformatiqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(machineService.create(authentication.getName(), request));
    }

    /** Mise à jour. */
    @PutMapping("/{id}")
    public ResponseEntity<MachineInformatiqueResponse> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody MachineInformatiqueRequest request) {
        return ResponseEntity.ok(machineService.update(authentication.getName(), id, request));
    }

    /** Suppression. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        machineService.delete(authentication.getName(), id);
    }
}
