package biblioteca.controller;

import biblioteca.dao.LivroDAO;
import biblioteca.model.Livro;
import biblioteca.view.LivroView;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

public class LivroController {
    private final LivroView tela;
    private final LivroDAO dao;
    private int idSelecionado;

    public LivroController(LivroView tela, LivroDAO dao) {
        this.tela = tela;
        this.dao = dao;
        tela.aoListar(this::listar);
        tela.aoBuscar(() -> executar(this::pesquisar));
        tela.aoConsultar(() -> executar(this::consultarId));
        tela.aoSelecionar(this::selecionar);
        tela.aoNovo(this::limparFormulario);
        tela.aoSalvar(() -> executar(this::salvar));
        tela.aoExcluir(() -> executar(this::excluir));
    }

    public void listar() {
        executar(() -> mostrarResultados(dao.listar()));
    }

    private void pesquisar() throws SQLException {
        String termo = tela.filtro().strip();
        mostrarResultados(termo.isEmpty() ? dao.listar() : dao.pesquisar(termo));
    }

    private void consultarId() throws SQLException {
        int id = inteiro(tela.idBusca(), "ID", 1);
        var livro = dao.buscarPorId(id);
        if (livro.isPresent()) {
            mostrarResultados(List.of(livro.get()));
            selecionar(livro.get());
        } else {
            mostrarResultados(List.of());
            tela.mostrarStatus("Nenhum livro com esse ID.");
        }
    }

    private void mostrarResultados(List<Livro> livros) {
        limparFormulario();
        tela.mostrarLivros(livros);
        tela.mostrarStatus(livros.size() + " livro(s) encontrado(s).");
    }

    private void selecionar(Livro livro) {
        idSelecionado = livro.id();
        tela.preencher(livro);
    }

    private void limparFormulario() {
        idSelecionado = 0;
        tela.limparFormulario();
    }

    private void salvar() throws SQLException {
        LivroView.Campos campos = tela.campos();
        var livro = new Livro(idSelecionado,
                texto(campos.titulo(), "Título", 150),
                texto(campos.autor(), "Autor", 100),
                texto(campos.editora(), "Editora", 100),
                inteiro(campos.ano(), "Ano", 1),
                texto(campos.isbn(), "ISBN", 20),
                inteiro(campos.quantidade(), "Quantidade", 0));

        String mensagem;
        if (livro.id() == 0) {
            dao.cadastrar(livro);
            mensagem = "Livro cadastrado.";
        } else {
            mensagem = dao.atualizar(livro) ? "Livro atualizado." : "Livro não encontrado.";
        }
        atualizarAposGravacao(mensagem);
    }

    private void excluir() throws SQLException {
        if (idSelecionado > 0 && tela.confirmarExclusao(idSelecionado)) {
            boolean excluido = dao.excluir(idSelecionado);
            atualizarAposGravacao(excluido ? "Livro excluído." : "Livro não encontrado.");
        }
    }

    private void atualizarAposGravacao(String mensagem) throws SQLException {
        mostrarResultados(List.of());
        tela.mostrarStatus(mensagem);
        tela.mostrarLivros(dao.listar());
    }

    private String texto(String valor, String campo, int limite) {
        String limpo = valor.strip();
        if (limpo.isEmpty() || limpo.codePointCount(0, limpo.length()) > limite) {
            throw new IllegalArgumentException(campo + " deve ter de 1 a " + limite + " caracteres.");
        }
        return limpo;
    }

    private int inteiro(String valor, String campo, int minimo) {
        try {
            int numero = Integer.parseInt(valor.strip());
            if (numero >= minimo) {
                return numero;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " deve ser um número inteiro válido.");
        }
        throw new IllegalArgumentException(campo + " deve ser maior ou igual a " + minimo + ".");
    }

    private void executar(Operacao operacao) {
        try {
            operacao.executar();
        } catch (IllegalArgumentException e) {
            tela.mensagem(e.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            String mensagem = e.getErrorCode() == 1062 ? "Já existe um livro com esse ISBN."
                    : "Não foi possível concluir a operação no banco de dados.";
            tela.mensagem(mensagem, JOptionPane.ERROR_MESSAGE);
        }
    }

    @FunctionalInterface
    private interface Operacao {
        void executar() throws SQLException;
    }
}
