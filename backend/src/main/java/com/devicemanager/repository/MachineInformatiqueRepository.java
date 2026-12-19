package com.devicemanager.repository;

import com.devicemanager.entity.MachineInformatique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux machines du parc informatique.
 */
public interface MachineInformatiqueRepository extends JpaRepository<MachineInformatique, Long> {

    @Query("""
            SELECT DISTINCT m FROM MachineInformatique m
            LEFT JOIN FETCH m.section
            LEFT JOIN FETCH m.identifiants
            WHERE m.parc.id = :parcId
            ORDER BY m.nom
            """)
    List<MachineInformatique> findAllByParcId(@Param("parcId") Long parcId);

    @Query("""
            SELECT m FROM MachineInformatique m
            LEFT JOIN FETCH m.section
            LEFT JOIN FETCH m.identifiants
            JOIN FETCH m.parc p
            JOIN FETCH p.casino
            WHERE m.id = :id
            """)
    Optional<MachineInformatique> findByIdWithDetails(@Param("id") Long id);

    boolean existsByParcIdAndNomIgnoreCase(Long parcId, String nom);

    boolean existsByParcIdAndNomIgnoreCaseAndIdNot(Long parcId, String nom, Long id);

    long countByParcId(Long parcId);

    long countBySectionId(Long sectionId);
}
