package com.devicemanager.controller;

import com.devicemanager.dto.ParcPublicShareDto;
import com.devicemanager.dto.ParcPublicShareRequest;
import com.devicemanager.dto.ParcPublicShareSendResponse;
import com.devicemanager.service.ParcPublicShareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Administration des liens e-mail de consultation lecture seule du parc courant.
 */
@RestController
@RequestMapping("/api/parcs/shares")
@RequiredArgsConstructor
public class ParcPublicShareController {

    private final ParcPublicShareService shareService;

    /** Liste les liens actifs. */
    @GetMapping
    public ResponseEntity<List<ParcPublicShareDto>> list(Authentication authentication) {
        return ResponseEntity.ok(shareService.list(authentication.getName()));
    }

    /** Crée un lien et l'envoie au destinataire. */
    @PostMapping
    public ResponseEntity<ParcPublicShareSendResponse> send(
            Authentication authentication,
            @Valid @RequestBody ParcPublicShareRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shareService.send(authentication.getName(), request.getEmail()));
    }

    /** Révoque un lien. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(Authentication authentication, @PathVariable Long id) {
        shareService.revoke(authentication.getName(), id);
    }
}
