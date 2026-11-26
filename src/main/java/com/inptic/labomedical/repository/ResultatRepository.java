package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.Resultat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResultatRepository extends JpaRepository<Resultat, Long> {

    @Query("SELECT r FROM Resultat r "
         + "JOIN FETCH r.demandeAnalyse d "
         + "JOIN FETCH d.patient "
         + "JOIN FETCH r.analyse "
         + "LEFT JOIN FETCH r.valeurReference "
         + "WHERE r.id = :id")
    Optional<Resultat> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT r FROM Resultat r "
         + "JOIN FETCH r.analyse "
         + "LEFT JOIN FETCH r.valeurReference "
         + "WHERE r.demandeAnalyse.id = :demandeId ORDER BY r.id ASC")
    List<Resultat> findByDemandeAnalyseIdWithDetails(@Param("demandeId") Long demandeId);

    long countByValideFalse();

    long countByAnormalTrue();

    boolean existsByAnalyseId(Long analyseId);
}
