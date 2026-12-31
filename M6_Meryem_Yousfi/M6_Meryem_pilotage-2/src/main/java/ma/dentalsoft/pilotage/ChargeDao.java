package ma.dentalsoft.pilotage;

import java.time.LocalDate;
import java.util.List;

public interface ChargeDao {
    Charge ajouter(Charge charge);
    boolean supprimer(long id);
    /** Charges entre debut inclus et fin exclue. */
    List<Charge> lister(LocalDate debut, LocalDate fin);
}
