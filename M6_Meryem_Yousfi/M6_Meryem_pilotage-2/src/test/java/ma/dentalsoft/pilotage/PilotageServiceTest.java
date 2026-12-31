package ma.dentalsoft.pilotage;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

class PilotageServiceTest {
    private final StatsDao stats = new StatsDao() {
        public int nombrePatients() { return 2; }
        public int nombreRendezVous(LocalDate d, LocalDate f) { return 3; }
        public BigDecimal recettes(LocalDate d, LocalDate f) { return new BigDecimal("500.00"); }
    };
    private final PilotageService service = new PilotageService(new MemoryChargeDao(), stats, () -> true);

    private void ajouter(String montant, LocalDate date) {
        service.ajouterCharge("Gants", "Fournitures", new BigDecimal(montant), date);
    }

    @Test void resultatDuMoisSeulement() {
        ajouter("100.00", LocalDate.of(2026, 12, 1));
        ajouter("50.00", LocalDate.of(2026, 12, 31));
        ajouter("999.00", LocalDate.of(2027, 1, 1));
        Indicateurs i = service.indicateurs(YearMonth.of(2026, 12));
        assertEquals(new BigDecimal("150.00"), i.charges());
        assertEquals(new BigDecimal("350.00"), i.resultat());
    }

    @Test void montantNegatifRefuse() {
        assertThrows(IllegalArgumentException.class, () -> ajouter("-1", LocalDate.now()));
    }

    @Test void utilisateurNonAutorise() {
        PilotageService refuse = new PilotageService(new MemoryChargeDao(), stats, () -> false);
        assertThrows(SecurityException.class, () -> refuse.indicateurs(YearMonth.now()));
    }
}
