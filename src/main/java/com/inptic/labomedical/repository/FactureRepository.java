package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.enums.StatutPaiement;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumero(String numero);

    @Query("SELECT f FROM Facture f "
         + "JOIN FETCH f.demandeAnalyse d "
         + "JOIN FETCH d.patient "
         + "LEFT JOIN FETCH d.resultats r "
         + "LEFT JOIN FETCH r.analyse "
         + "WHERE f.id = :id")
    Optional<Facture> findByIdWithDetails(@Param("id") Long id);

    @Query(value = "SELECT f FROM Facture f JOIN FETCH f.demandeAnalyse d JOIN FETCH d.patient p "
         + "WHERE (:q IS NULL OR :q = '' OR LOWER(f.numero) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(d.reference) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%'))) "
         + "AND (:statut IS NULL OR f.statutPaiement = :statut)",
           countQuery = "SELECT COUNT(f) FROM Facture f JOIN f.demandeAnalyse d JOIN d.patient p "
         + "WHERE (:q IS NULL OR :q = '' OR LOWER(f.numero) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(d.reference) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%'))) "
         + "AND (:statut IS NULL OR f.statutPaiement = :statut)")
    Page<Facture> search(@Param("q") String q, @Param("statut") StatutPaiement statut, Pageable pageable);

    @Query("SELECT COALESCE(SUM(f.montantTotal), 0) FROM Facture f")
    BigDecimal sumMontantTotal();

    @Query("SELECT COALESCE(SUM(f.montantPaye), 0) FROM Facture f")
    BigDecimal sumMontantPaye();

    long countByStatutPaiementNot(StatutPaiement statut);
}
