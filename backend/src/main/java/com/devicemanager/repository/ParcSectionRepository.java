package com.devicemanager.repository;

import com.devicemanager.entity.ParcSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux sections d'un parc informatique.
 */
public interface ParcSectionRepository extends JpaRepository<ParcSection, Long> {

    List<ParcSection> findByParcIdOrderByNomAsc(Long parcId);

    Optional<ParcSection> findByIdAndParcId(Long id, Long parcId);

    boolean existsByParcIdAndNomIgnoreCase(Long parcId, String nom);

    boolean existsByParcIdAndNomIgnoreCaseAndIdNot(Long parcId, String nom, Long id);

    long countByParcId(Long parcId);
}
