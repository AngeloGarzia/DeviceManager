package com.devicemanager.repository;

import com.devicemanager.entity.MasEvenement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Journal des événements de vie MAS.
 */
public interface MasEvenementRepository extends JpaRepository<MasEvenement, Long> {

    @Query("""
            select e from MasEvenement e
            join fetch e.mas
            where e.atelier.id = :atelierId
              and e.occurredAt >= :from
              and e.occurredAt < :to
            order by e.occurredAt asc, e.id asc
            """)
    List<MasEvenement> findByAtelierBetween(
            @Param("atelierId") Long atelierId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
