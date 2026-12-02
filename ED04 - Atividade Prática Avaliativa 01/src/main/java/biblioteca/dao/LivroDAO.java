package biblioteca.dao;

import biblioteca.database.DatabaseConnection;
import biblioteca.model.Livro;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivroDAO {
    private static final String SELECT =
            "SELECT id, titulo, autor, editora, ano_publicacao, isbn, quantidade FROM livro";

    public List<Livro> listar() throws SQLException {
        return consultar(SELECT + " ORDER BY titulo, id");
    }

    public Optional<Livro> buscarPorId(int id) throws SQLException {
        return consultar(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    public List<Livro> pesquisar(String termo) throws SQLException {
        String filtro = "%" + termo.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return consultar(SELECT + " WHERE titulo LIKE ? ESCAPE '!' OR autor LIKE ? ESCAPE '!'"
                + " ORDER BY titulo, id", filtro, filtro);
    }

    private List<Livro> consultar(String sql, Object... parametros) throws SQLException {
        List<Livro> livros = new ArrayList<>();
        try (var conexao = DatabaseConnection.getInstance().abrirConexao();
             var comando = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }
            try (var resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    livros.add(lerLivro(resultado));
                }
            }
        }
        return livros;
    }

    public void cadastrar(Livro livro) throws SQLException {
        String sql = """
                INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        gravar(sql, livro, false);
    }

    public boolean atualizar(Livro livro) throws SQLException {
        String sql = """
                UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?,
                    isbn = ?, quantidade = ? WHERE id = ?
                """;
        return gravar(sql, livro, true);
    }

    private boolean gravar(String sql, Livro livro, boolean atualizar) throws SQLException {
        try (var conexao = DatabaseConnection.getInstance().abrirConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, livro.titulo());
            comando.setString(2, livro.autor());
            comando.setString(3, livro.editora());
            comando.setInt(4, livro.anoPublicacao());
            comando.setString(5, livro.isbn());
            comando.setInt(6, livro.quantidade());
            if (atualizar) {
                comando.setInt(7, livro.id());
            }
            return comando.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        try (var conexao = DatabaseConnection.getInstance().abrirConexao();
             var comando = conexao.prepareStatement("DELETE FROM livro WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        }
    }

    private Livro lerLivro(ResultSet resultado) throws SQLException {
        return new Livro(resultado.getInt("id"), resultado.getString("titulo"),
                resultado.getString("autor"), resultado.getString("editora"),
                resultado.getInt("ano_publicacao"), resultado.getString("isbn"),
                resultado.getInt("quantidade"));
    }
}
