package ma.dentalsoft.pilotage;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Démonstration sans MySQL, avec des données fictives. */
public class DemoPilotage {
    public static void main(String[] args) {
        StatsDao stats = new StatsDao() {
            public int nombrePatients() { return 42; }
            public int nombreRendezVous(LocalDate d, LocalDate f) { return 18; }
            public BigDecimal recettes(LocalDate d, LocalDate f) { return new BigDecimal("12500.00"); }
        };
        PilotageService service = new PilotageService(new MemoryChargeDao(), stats, () -> true);
        service.ajouterCharge("Loyer", "Local", new BigDecimal("4000.00"), LocalDate.now());
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("DentalSoft - Pilotage");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new DashboardPanel(service));
            f.setSize(900, 550);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
