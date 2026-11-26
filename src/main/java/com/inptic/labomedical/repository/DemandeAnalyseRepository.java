package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.enums.StatutDemande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DemandeAnalyseRepository extends JpaRepository<DemandeAnalyse, Long> {

    Optional<DemandeAnalyse> findByReference(String reference);

    boolean existsByPatientId(Long patientId);

    long countByStatut(StatutDemande statut);

    @Query("SELECT DISTINCT d FROM DemandeAnalyse d "
         + "LEFT JOIN FETCH d.patient p "
         + "LEFT JOIN FETCH p.utilisateur "
         + "LEFT JOIN FETCH d.facture "
         + "LEFT JOIN FETCH d.resultats r "
         + "LEFT JOIN FETCH r.analyse "
         + "LEFT JOIN FETCH r.valeurReference "
         + "WHERE d.id = :id")
    Optional<DemandeAnalyse> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT d FROM DemandeAnalyse d "
         + "LEFT JOIN FETCH d.patient p "
         + "LEFT JOIN FETCH p.utilisateur "
         + "LEFT JOIN FETCH d.facture "
         + "LEFT JOIN FETCH d.resultats r "
         + "LEFT JOIN FETCH r.analyse "
         + "LEFT JOIN FETCH r.valeurReference "
         + "WHERE d.reference = :reference")
    Optional<DemandeAnalyse> findByReferenceWithDetails(@Param("reference") String reference);

    @Query(value = "SELECT d FROM DemandeAnalyse d JOIN FETCH d.patient p LEFT JOIN FETCH d.facture "
         + "WHERE (:q IS NULL OR :q = '' OR LOWER(d.reference) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.codePatient) LIKE LOWER(CONCAT('%', :q, '%'))) "
         + "AND (:statut IS NULL OR d.statut = :statut)",
           countQuery = "SELECT COUNT(d) FROM DemandeAnalyse d JOIN d.patient p "
         + "WHERE (:q IS NULL OR :q = '' OR LOWER(d.reference) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.codePatient) LIKE LOWER(CONCAT('%', :q, '%'))) "
         + "AND (:statut IS NULL OR d.statut = :statut)")
    Page<DemandeAnalyse> search(@Param("q") String q, @Param("statut") StatutDemande statut, Pageable pageable);

    @Query("SELECT DISTINCT d FROM DemandeAnalyse d "
         + "JOIN FETCH d.patient p "
         + "LEFT JOIN FETCH d.facture "
         + "LEFT JOIN FETCH d.resultats r "
         + "LEFT JOIN FETCH r.analyse "
         + "WHERE p.id = :patientId ORDER BY d.dateDemande DESC")
    List<DemandeAnalyse> findByPatientIdWithDetails(@Param("patientId") Long patientId);

    @Query("SELECT DISTINCT d FROM DemandeAnalyse d "
         + "JOIN FETCH d.patient p "
         + "LEFT JOIN FETCH d.facture "
         + "LEFT JOIN FETCH d.resultats r "
         + "LEFT JOIN FETCH r.analyse "
         + "WHERE d.statut IN :statuts ORDER BY d.dateDemande DESC")
    List<DemandeAnalyse> findByStatutInWithPatient(@Param("statuts") List<StatutDemande> statuts);

    @EntityGraph(attributePaths = {"patient"})
    List<DemandeAnalyse> findTop5ByOrderByDateDemandeDesc();
}
