package com.devicemanager.repository;

import com.devicemanager.entity.ParcPublicShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux liens publics de consultation d'un parc informatique.
 */
public interface ParcPublicShareRepository extends JpaRepository<ParcPublicShare, Long> {

    List<ParcPublicShare> findByParcIdAndRevokedAtIsNullOrderByCreatedAtDesc(Long parcId);

    List<ParcPublicShare> findByParcIdAndEmailIgnoreCaseAndRevokedAtIsNull(Long parcId, String email);

    Optional<ParcPublicShare> findByIdAndParcId(Long id, Long parcId);

    @Query("""
            SELECT s FROM ParcPublicShare s
            JOIN FETCH s.parc p
            JOIN FETCH p.casino c
            JOIN FETCH c.groupe
            WHERE s.tokenHash = :tokenHash
            """)
    Optional<ParcPublicShare> findByTokenHashWithParc(@Param("tokenHash") String tokenHash);
}
