package com.devicemanager.repository;

import com.devicemanager.entity.ParcInformatique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux parcs informatiques ({@link ParcInformatique}).
 */
public interface ParcInformatiqueRepository extends JpaRepository<ParcInformatique, Long> {

    Optional<ParcInformatique> findByCasinoId(Long casinoId);

    @Query("""
            SELECT DISTINCT p FROM ParcInformatique p
            JOIN FETCH p.casino c
            JOIN FETCH c.groupe
            LEFT JOIN FETCH p.responsables
            WHERE c.groupe.id = :groupeId
            ORDER BY c.nom, p.nom
            """)
    List<ParcInformatique> findAllByGroupeId(@Param("groupeId") Long groupeId);

    @Query("""
            SELECT p FROM ParcInformatique p
            JOIN FETCH p.casino c
            JOIN FETCH c.groupe
            LEFT JOIN FETCH p.coordonnees
            LEFT JOIN FETCH p.responsables
            WHERE p.id = :id
            """)
    Optional<ParcInformatique> findByIdWithCasino(@Param("id") Long id);

    @Query("""
            SELECT p FROM ParcInformatique p
            JOIN FETCH p.casino c
            JOIN FETCH c.groupe
            LEFT JOIN FETCH p.coordonnees
            LEFT JOIN FETCH p.responsables
            WHERE c.id = :casinoId
            """)
    Optional<ParcInformatique> findByCasinoIdWithCasino(@Param("casinoId") Long casinoId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ParcInformatique p SET p.utilise = :utilise WHERE p.casino.id = :casinoId")
    int updateUtiliseByCasinoId(@Param("casinoId") Long casinoId, @Param("utilise") boolean utilise);
}
