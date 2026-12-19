package com.devicemanager.repository;

import com.devicemanager.entity.Commande;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux demandes de commande ({@link Commande}).
 */
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    @Query("""
            select c from Commande c
            where c.atelier.id = :atelierId
              and (
                    (c.dateDemande >= :from and c.dateDemande < :to)
                 or (c.dateValidation is not null and c.dateValidation >= :from and c.dateValidation < :to)
                 or (c.dateReception is not null and c.dateReception >= :from and c.dateReception < :to)
              )
            order by c.dateDemande asc, c.id asc
            """)
    List<Commande> findByAtelierBetween(
            @Param("atelierId") Long atelierId,
            @Param("from") java.time.LocalDateTime from,
            @Param("to") java.time.LocalDateTime to);

    /**
     * Liste les commandes d'un atelier avec lignes, pièces, SFM, MAS et technicien pré-chargés.
     *
     * @param atelierId identifiant de l'atelier
     * @return commandes triées par date de demande décroissante
     */
    @Query("""
            select distinct c from Commande c
            left join fetch c.lignes l
            left join fetch l.device d
            left join fetch d.sfm
            left join fetch d.mas
            join fetch c.technicien
            where c.atelier.id = :atelierId
            order by c.dateDemande desc
            """)
    List<Commande> findAllWithRelationsOrderByDateDesc(@Param("atelierId") Long atelierId);

    /**
     * Identifiants des commandes récentes (sans JOIN FETCH — paginable côté SQL).
     */
    @Query("""
            select c.id from Commande c
            where c.atelier.id = :atelierId
            order by c.dateDemande desc
            """)
    List<Long> findIdsByAtelierIdOrderByDateDesc(@Param("atelierId") Long atelierId, Pageable pageable);

    /**
     * Charge le graphe relations pour un ensemble d'ids (évite de tout charger en mémoire).
     */
    @Query("""
            select distinct c from Commande c
            left join fetch c.lignes l
            left join fetch l.device d
            left join fetch d.sfm
            left join fetch d.mas
            join fetch c.technicien
            where c.id in :ids
            """)
    List<Commande> findWithRelationsByIds(@Param("ids") Collection<Long> ids);

    /**
     * Commandes dont au moins une ligne référence une pièce rattachée à l'une des MAS.
     */
    @Query("""
            select distinct c from Commande c
            left join fetch c.lignes l
            left join fetch l.device d
            left join fetch d.sfm
            left join fetch d.mas
            join fetch c.technicien
            where c.atelier.id = :atelierId
              and exists (
                    select 1 from CommandeLigne cl
                    join cl.device cd
                    where cl.commande = c
                      and cd.mas is not null
                      and cd.mas.id in :masIds
              )
            order by c.dateDemande desc
            """)
    List<Commande> findByAtelierAndDeviceMasIds(
            @Param("atelierId") Long atelierId,
            @Param("masIds") List<Long> masIds);

    /**
     * Compte les commandes d'un atelier dont le statut est dans la liste fournie.
     *
     * @param atelierId identifiant de l'atelier
     * @param statuses  statuts à inclure
     * @return nombre de commandes correspondantes
     */
    @Query("""
            select count(c) from Commande c
            where c.atelier.id = :atelierId
              and c.status in :statuses
            """)
    long countByAtelierIdAndStatusIn(
            @Param("atelierId") Long atelierId,
            @Param("statuses") List<String> statuses);

    /**
     * Commandes PENDING/SENT plus anciennes que {@code cutoff} (ateliers actifs).
     */
    @Query("""
            select distinct c from Commande c
            left join fetch c.lignes
            join fetch c.atelier a
            join fetch a.casino cas
            join fetch cas.groupe
            join fetch c.technicien
            where c.status in :statuses
              and c.dateDemande < :cutoff
              and a.utilise = true
              and cas.utilise = true
            order by c.dateDemande asc
            """)
    List<Commande> findStalePendingAcrossAteliers(
            @Param("statuses") List<String> statuses,
            @Param("cutoff") java.time.LocalDateTime cutoff);

    /**
     * Charge une commande par identifiant et atelier avec toutes ses relations.
     *
     * @param id        identifiant de la commande
     * @param atelierId identifiant de l'atelier (contrôle multi-tenant)
     * @return commande trouvée ou vide
     */
    @Query("""
            select distinct c from Commande c
            left join fetch c.lignes l
            left join fetch l.device d
            left join fetch d.sfm
            left join fetch d.mas
            join fetch c.technicien
            join fetch c.atelier
            where c.id = :id and c.atelier.id = :atelierId
            """)
    Optional<Commande> findByIdWithRelations(@Param("id") Long id, @Param("atelierId") Long atelierId);

    /**
     * Compte le nombre total de commandes d'un atelier.
     *
     * @param atelierId identifiant de l'atelier
     * @return nombre de commandes
     */
    long countByAtelierId(Long atelierId);

    /**
     * Passe atomiquement une commande d'un statut attendu à un nouveau statut (anti double-réception).
     *
     * @return 1 si la transition a été appliquée, 0 sinon
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Commande c
            set c.status = :newStatus
            where c.id = :id
              and c.atelier.id = :atelierId
              and c.status = :expectedStatus
            """)
    int claimStatus(
            @Param("id") Long id,
            @Param("atelierId") Long atelierId,
            @Param("expectedStatus") String expectedStatus,
            @Param("newStatus") String newStatus);
}
