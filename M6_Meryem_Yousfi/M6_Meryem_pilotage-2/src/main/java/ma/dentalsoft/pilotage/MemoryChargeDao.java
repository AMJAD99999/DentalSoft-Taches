package ma.dentalsoft.pilotage;

import java.time.LocalDate;
import java.util.*;

public class MemoryChargeDao implements ChargeDao {
    private final Map<Long, Charge> charges = new LinkedHashMap<>();
    private long prochainId = 1;

    public Charge ajouter(Charge c) {
        Charge n = new Charge(prochainId++, c.libelle(), c.categorie(), c.montant(), c.date());
        charges.put(n.id(), n);
        return n;
    }

    public boolean supprimer(long id) { return charges.remove(id) != null; }

    public List<Charge> lister(LocalDate debut, LocalDate fin) {
        return charges.values().stream()
                .filter(c -> !c.date().isBefore(debut) && c.date().isBefore(fin))
                .sorted(Comparator.comparing(Charge::date).thenComparing(Charge::id))
                .toList();
    }
}
