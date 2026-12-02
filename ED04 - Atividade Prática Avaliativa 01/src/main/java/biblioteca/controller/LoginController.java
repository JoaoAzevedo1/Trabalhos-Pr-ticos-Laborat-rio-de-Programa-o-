package biblioteca.controller;

import biblioteca.dao.LivroDAO;
import biblioteca.dao.UsuarioDAO;
import biblioteca.model.Usuario;
import biblioteca.view.LivroView;
import biblioteca.view.LoginView;
import biblioteca.view.MenuPrincipalView;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;

public class LoginController {
    private final LoginView tela;
    private final UsuarioDAO dao;

    public LoginController(LoginView tela, UsuarioDAO dao) {
        this.tela = tela;
        this.dao = dao;
        tela.aoEntrar(this::entrar);
    }

    private void entrar() {
        String email = tela.email().strip();
        char[] senha = tela.senha();
        try {
            if (email.isEmpty() || senha.length == 0) {
                tela.mensagem("Informe o e-mail e a senha.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            var usuario = dao.autenticar(email, senha);
            if (usuario.isEmpty()) {
                tela.mensagem("E-mail ou senha inválidos.", JOptionPane.WARNING_MESSAGE);
                return;
            }
            abrirMenu(usuario.get());
        } catch (SQLException e) {
            tela.mensagem("Não foi possível acessar o banco. Confira a conexão e as configurações.",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(senha, '\0');
            tela.limparSenha();
        }
    }

    private void abrirMenu(Usuario usuario) {
        var livros = new LivroView();
        var controller = new LivroController(livros, new LivroDAO());
        var menu = new MenuPrincipalView(usuario.nome(), livros);
        menu.aoGerenciarLivros(controller::listar);
        menu.aoSair(() -> {
            menu.dispose();
            tela.setLocationRelativeTo(null);
            tela.setVisible(true);
        });
        tela.setVisible(false);
        menu.setVisible(true);
        controller.listar();
    }
}
