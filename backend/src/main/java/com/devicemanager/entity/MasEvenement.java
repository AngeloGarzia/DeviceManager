package com.devicemanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Événement daté de la vie d'une MAS (création, statut, bon de destruction).
 */
@Entity
@Table(name = "mas_evenement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasEvenement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "mas_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mas_evenement_mas"))
    private Mas mas;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "atelier_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mas_evenement_atelier"))
    private Atelier atelier;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_event", nullable = false, length = 40)
    private MasEvenementType type;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "mas_numero", nullable = false, length = 80)
    private String masNumero;

    @Column(length = 500)
    private String detail;
}
