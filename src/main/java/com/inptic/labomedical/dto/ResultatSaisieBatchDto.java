package com.inptic.labomedical.dto;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

public class ResultatSaisieBatchDto {

    @Valid
    private List<ResultatSaisieDto> resultats = new ArrayList<>();

    public List<ResultatSaisieDto> getResultats() {
        return resultats;
    }

    public void setResultats(List<ResultatSaisieDto> resultats) {
        this.resultats = resultats;
    }
}
