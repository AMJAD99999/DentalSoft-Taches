package ma.dentalsoft.pilotage;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class JdbcStatsDao implements StatsDao {
    // A VERIFIER avec M2, M3 et M5 : noms des tables et des colonnes.
    private static final String PATIENTS = "SELECT COUNT(*) FROM patient";
    private static final String RDV =
            "SELECT COUNT(*) FROM rendez_vous WHERE date_heure >= ? AND date_heure < ?";
    private static final String RECETTES =
            "SELECT COALESCE(SUM(montant),0) FROM paiement WHERE date_paiement >= ? AND date_paiement < ?";

    private final ConnectionProvider db;

    public JdbcStatsDao(ConnectionProvider db) { this.db = db; }

    public int nombrePatients() { return valeur(PATIENTS).intValue(); }

    public int nombreRendezVous(LocalDate d, LocalDate f) { return valeur(RDV, d, f).intValue(); }

    public BigDecimal recettes(LocalDate d, LocalDate f) { return valeur(RECETTES, d, f); }

    private BigDecimal valeur(String sql, LocalDate... dates) {
        try (Connection cn = db.get(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < dates.length; i++) ps.setDate(i + 1, Date.valueOf(dates[i]));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Statistiques indisponibles.", e);
        }
    }
}
