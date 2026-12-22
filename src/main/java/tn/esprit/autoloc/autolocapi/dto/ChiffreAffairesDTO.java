package tn.esprit.autoloc.autolocapi.dto;

import java.math.BigDecimal;

public record ChiffreAffairesDTO(
        Long idAgence, String nom, BigDecimal chiffreAffaires) {
    public ChiffreAffairesDTO {
        if (chiffreAffaires == null) {
            chiffreAffaires = BigDecimal.ZERO;
        }
    }
}
