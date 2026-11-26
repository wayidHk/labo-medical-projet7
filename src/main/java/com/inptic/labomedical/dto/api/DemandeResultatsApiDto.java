package com.inptic.labomedical.dto.api;

import java.time.LocalDateTime;
import java.util.List;

public record DemandeResultatsApiDto(
        String reference,
        String codePatient,
        String nomPatient,
        LocalDateTime dateDemande,
        String medecinPrescripteur,
        String statut,
        LocalDateTime dateValidation,
        LocalDateTime dateRemise,
        List<ResultatApiDto> resultats
) {
}
