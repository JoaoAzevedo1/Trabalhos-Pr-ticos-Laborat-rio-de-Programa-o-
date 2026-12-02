package biblioteca.factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    private final String url = System.getenv().getOrDefault("BIBLIOTECA_DB_URL",
            "jdbc:mysql://localhost:3306/biblioteca_db");
    private final String usuario = System.getenv().getOrDefault("BIBLIOTECA_DB_USUARIO", "root");
    private final String senha = System.getenv().getOrDefault(" ", "");

    public Connection abrirConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
