package com.devicemanager.controller;

import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.dto.PublicParcResponse;
import com.devicemanager.service.ParcPublicShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API publique : consultation lecture seule d'un parc informatique via jeton e-mail.
 */
@RestController
@RequestMapping("/api/public/parc")
@RequiredArgsConstructor
public class PublicParcController {

    private final ParcPublicShareService shareService;

    /** Parc entier. */
    @GetMapping("/{token}")
    public ResponseEntity<PublicParcResponse> parc(@PathVariable String token) {
        return ResponseEntity.ok(shareService.publicParc(token));
    }

    /** Fiche d'une machine. */
    @GetMapping("/{token}/machines/{id}")
    public ResponseEntity<MachineInformatiqueResponse> machine(
            @PathVariable String token,
            @PathVariable Long id) {
        return ResponseEntity.ok(shareService.publicMachine(token, id));
    }
}
