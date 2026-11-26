package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.JournalAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JournalActionRepository extends JpaRepository<JournalAction, Long> {

    @Query("SELECT j FROM JournalAction j WHERE "
         + "(:q IS NULL OR :q = '' OR LOWER(j.utilisateur) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(j.action) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(j.entite) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(j.details) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<JournalAction> search(@Param("q") String q, Pageable pageable);
}
