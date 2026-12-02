package biblioteca.dao;

import biblioteca.database.DatabaseConnection;
import biblioteca.model.Usuario;
import biblioteca.seguranca.Senha;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {
    public Optional<Usuario> autenticar(String email, char[] senha) throws SQLException {
        String sql = "SELECT id, nome, email, senha FROM usuario WHERE email = ?";
        try (var conexao = DatabaseConnection.getInstance().abrirConexao();
             var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, email);
            try (var resultado = comando.executeQuery()) {
                if (resultado.next() && Senha.confere(senha, resultado.getString("senha"))) {
                    return Optional.of(new Usuario(resultado.getInt("id"),
                            resultado.getString("nome"), resultado.getString("email")));
                }
                return Optional.empty();
            }
        }
    }
}
