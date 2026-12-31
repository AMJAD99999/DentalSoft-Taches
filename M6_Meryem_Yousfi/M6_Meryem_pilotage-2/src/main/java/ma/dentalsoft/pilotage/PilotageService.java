package ma.dentalsoft.pilotage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.BooleanSupplier;

public class PilotageService {
    private final ChargeDao chargeDao;
    private final StatsDao statsDao;
    private final BooleanSupplier autorise;

    /** autorise : à brancher sur AuthorizationService (M1). */
    public PilotageService(ChargeDao chargeDao, StatsDao statsDao, BooleanSupplier autorise) {
        this.chargeDao = chargeDao;
        this.statsDao = statsDao;
        this.autorise = autorise;
    }

    public Charge ajouterCharge(String libelle, String categorie, BigDecimal montant, LocalDate date) {
        verifierDroit();
        if (libelle == null || libelle.isBlank()) throw new IllegalArgumentException("Libellé obligatoire.");
        if (categorie == null || categorie.isBlank()) throw new IllegalArgumentException("Catégorie obligatoire.");
        if (montant == null || montant.signum() <= 0 || montant.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Montant positif, 2 décimales au maximum.");
        if (date == null) throw new IllegalArgumentException("Date obligatoire.");
        return chargeDao.ajouter(new Charge(0, libelle.strip(), categorie.strip(), montant, date));
    }

    public void supprimerCharge(long id) {
        verifierDroit();
        if (!chargeDao.supprimer(id)) throw new IllegalArgumentException("Charge introuvable.");
    }

    public List<Charge> charges(YearMonth mois) {
        verifierDroit();
        return chargeDao.lister(mois.atDay(1), mois.plusMonths(1).atDay(1));
    }

    public Indicateurs indicateurs(YearMonth mois) {
        BigDecimal total = charges(mois).stream().map(Charge::montant).reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate debut = mois.atDay(1), fin = mois.plusMonths(1).atDay(1);
        return new Indicateurs(statsDao.nombrePatients(), statsDao.nombreRendezVous(debut, fin),
                statsDao.recettes(debut, fin), total);
    }

    private void verifierDroit() {
        if (!autorise.getAsBoolean()) throw new SecurityException("Accès refusé.");
    }
}
