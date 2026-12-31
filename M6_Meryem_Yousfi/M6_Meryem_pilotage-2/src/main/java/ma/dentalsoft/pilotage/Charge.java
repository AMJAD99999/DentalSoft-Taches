package ma.dentalsoft.pilotage;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Une charge du cabinet. id = 0 tant qu'elle n'est pas enregistrée. */
public record Charge(long id, String libelle, String categorie, BigDecimal montant, LocalDate date) {}
