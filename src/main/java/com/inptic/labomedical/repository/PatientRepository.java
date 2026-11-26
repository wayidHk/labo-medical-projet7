package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.Patient;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByCodePatient(String codePatient);

    Optional<Patient> findByUtilisateurUsername(String username);

    boolean existsByCodePatient(String codePatient);

    @Query("SELECT p FROM Patient p WHERE "
         + "(:q IS NULL OR :q = '' OR LOWER(p.codePatient) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(p.telephone) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Patient> search(@Param("q") String q, Pageable pageable);

    @Query("SELECT p FROM Patient p LEFT JOIN FETCH p.utilisateur WHERE p.id = :id")
    Optional<Patient> findByIdWithUtilisateur(@Param("id") Long id);
}
