package ma.dentalsoft.pilotage;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Périodes : debut inclus, fin exclue. */
public interface StatsDao {
    int nombrePatients();
    int nombreRendezVous(LocalDate debut, LocalDate fin);
    BigDecimal recettes(LocalDate debut, LocalDate fin);
}
