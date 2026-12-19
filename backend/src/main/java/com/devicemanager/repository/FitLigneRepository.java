package com.devicemanager.repository;

import com.devicemanager.entity.FitLigne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Accès aux lignes d'historique FIT.
 */
public interface FitLigneRepository extends JpaRepository<FitLigne, Long> {

    @Query("""
            select l from FitLigne l
            join fetch l.fit f
            left join fetch f.mas
            where f.atelier.id = :atelierId
              and l.dateOperation >= :from
              and l.dateOperation <= :to
            order by l.dateOperation asc, l.id asc
            """)
    List<FitLigne> findByAtelierBetween(
            @Param("atelierId") Long atelierId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}
