package com.inptic.labomedical.repository;

import com.inptic.labomedical.entity.ValeurReference;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValeurReferenceRepository extends JpaRepository<ValeurReference, Long> {

    List<ValeurReference> findByAnalyseIdOrderByParametreAsc(Long analyseId);
}
