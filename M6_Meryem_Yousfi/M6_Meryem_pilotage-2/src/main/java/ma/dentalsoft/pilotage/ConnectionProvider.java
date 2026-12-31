package ma.dentalsoft.pilotage;

import java.sql.Connection;
import java.sql.SQLException;

/** A brancher sur la classe de connexion de M1. */
@FunctionalInterface
public interface ConnectionProvider {
    Connection get() throws SQLException;
}
