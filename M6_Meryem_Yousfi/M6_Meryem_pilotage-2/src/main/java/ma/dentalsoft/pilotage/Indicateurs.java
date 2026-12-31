package ma.dentalsoft.pilotage;

import java.math.BigDecimal;

public record Indicateurs(int patients, int rendezVous, BigDecimal recettes, BigDecimal charges) {
    public BigDecimal resultat() { return recettes.subtract(charges); }
}
