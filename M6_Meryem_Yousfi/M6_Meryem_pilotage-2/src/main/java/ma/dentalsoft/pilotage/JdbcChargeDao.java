package ma.dentalsoft.pilotage;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcChargeDao implements ChargeDao {
    private final ConnectionProvider db;

    public JdbcChargeDao(ConnectionProvider db) { this.db = db; }

    @Override
    public Charge ajouter(Charge c) {
        String sql = "INSERT INTO charge(libelle, categorie, montant, date_charge) VALUES (?,?,?,?)";
        try (Connection cn = db.get();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.libelle());
            ps.setString(2, c.categorie());
            ps.setBigDecimal(3, c.montant());
            ps.setDate(4, Date.valueOf(c.date()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new Charge(rs.getLong(1), c.libelle(), c.categorie(), c.montant(), c.date());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Enregistrement impossible.", e);
        }
    }

    @Override
    public boolean supprimer(long id) {
        try (Connection cn = db.get();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM charge WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Suppression impossible.", e);
        }
    }

    @Override
    public List<Charge> lister(LocalDate debut, LocalDate fin) {
        String sql = "SELECT id, libelle, categorie, montant, date_charge FROM charge "
                + "WHERE date_charge >= ? AND date_charge < ? ORDER BY date_charge, id";
        try (Connection cn = db.get(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            List<Charge> liste = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Charge(rs.getLong(1), rs.getString(2), rs.getString(3),
                            rs.getBigDecimal(4), rs.getDate(5).toLocalDate()));
                }
            }
            return liste;
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible.", e);
        }
    }
}
