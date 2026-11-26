package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.entity.enums.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<Utilisateur> findByRoleAndActifTrue(Role role);

    @Query("SELECT u FROM Utilisateur u WHERE "
         + "(:q IS NULL OR :q = '' OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(u.nomComplet) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Utilisateur> search(@Param("q") String q, Pageable pageable);
}
