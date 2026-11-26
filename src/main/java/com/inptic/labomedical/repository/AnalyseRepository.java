package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.Analyse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnalyseRepository extends JpaRepository<Analyse, Long> {

    Optional<Analyse> findByCode(String code);

    boolean existsByCode(String code);

    List<Analyse> findByActifTrueOrderByCategorieAscLibelleAsc();

    @Query("SELECT DISTINCT a FROM Analyse a LEFT JOIN FETCH a.valeursReference WHERE a.id = :id")
    Optional<Analyse> findByIdWithValeursReference(@Param("id") Long id);

    @Query("SELECT a FROM Analyse a WHERE "
         + "(:q IS NULL OR :q = '' OR LOWER(a.code) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(a.libelle) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(a.categorie) LIKE LOWER(CONCAT('%', :q, '%'))) "
         + "AND (:categorie IS NULL OR :categorie = '' OR a.categorie = :categorie)")
    Page<Analyse> search(@Param("q") String q, @Param("categorie") String categorie, Pageable pageable);

    @Query("SELECT DISTINCT a.categorie FROM Analyse a ORDER BY a.categorie")
    List<String> findAllCategories();
}
