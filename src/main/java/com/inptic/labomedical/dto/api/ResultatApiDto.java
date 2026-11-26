package com.inptic.labomedical.dto.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResultatApiDto(
        Long id,
        String codeAnalyse,
        String libelleAnalyse,
        BigDecimal valeurNumerique,
        String valeurTexte,
        String unite,
        BigDecimal borneMin,
        BigDecimal borneMax,
        boolean anormal,
        String niveauAlerte,
        boolean valide,
        String interpretationBiologiste,
        String validePar,
        LocalDateTime dateValidation
) {
}
