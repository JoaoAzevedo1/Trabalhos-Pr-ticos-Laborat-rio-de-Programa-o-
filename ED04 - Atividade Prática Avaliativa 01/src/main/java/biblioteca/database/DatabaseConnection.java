package biblioteca.database;

import biblioteca.factory.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final DatabaseConnection INSTANCIA = new DatabaseConnection();
    private final ConnectionFactory factory = new ConnectionFactory();

    private DatabaseConnection() {}

    public static DatabaseConnection getInstance() {
        return INSTANCIA;
    }

    public Connection abrirConexao() throws SQLException {
        return factory.abrirConexao();
    }
}
