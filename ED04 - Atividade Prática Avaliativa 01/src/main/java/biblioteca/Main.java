package biblioteca;

import biblioteca.controller.LoginController;
import biblioteca.dao.UsuarioDAO;
import biblioteca.view.LoginView;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginView tela = new LoginView();
            new LoginController(tela, new UsuarioDAO());
            tela.setVisible(true);
        });
    }
}
