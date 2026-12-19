package com.devicemanager.service;

import com.devicemanager.entity.Mas;
import com.devicemanager.entity.MasEvenement;
import com.devicemanager.entity.MasEvenementType;
import com.devicemanager.entity.MasStatut;
import com.devicemanager.repository.MasEvenementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Enregistre les événements de vie d'une MAS pour le rapport d'activité.
 */
@Service
@RequiredArgsConstructor
public class MasEvenementService {

    private final MasEvenementRepository masEvenementRepository;

    @Transactional
    public void recordCreation(Mas mas) {
        String statut = mas.getStatut() == null ? MasStatut.UTILISEE.label() : mas.getStatut().label();
        record(mas, MasEvenementType.CREATION, "Création — " + statut);
    }

    @Transactional
    public void recordStatut(Mas mas, MasStatut statut, String detail) {
        record(mas, MasEvenementType.fromStatut(statut), detail);
    }

    @Transactional
    public void recordBonDestruction(Mas mas, String fileName) {
        String detail = fileName == null || fileName.isBlank()
                ? "Bon de destruction associé"
                : "Bon de destruction associé : " + fileName;
        record(mas, MasEvenementType.BON_DESTRUCTION, detail);
    }

    private void record(Mas mas, MasEvenementType type, String detail) {
        if (mas == null || mas.getId() == null || mas.getAtelier() == null) {
            return;
        }
        String numero = mas.getNumero() == null || mas.getNumero().isBlank() ? "?" : mas.getNumero();
        String trimmed = detail == null ? null : detail.trim();
        if (trimmed != null && trimmed.length() > 500) {
            trimmed = trimmed.substring(0, 500);
        }
        masEvenementRepository.save(MasEvenement.builder()
                .mas(mas)
                .atelier(mas.getAtelier())
                .type(type)
                .occurredAt(LocalDateTime.now())
                .masNumero(numero)
                .detail(trimmed)
                .build());
    }
}
