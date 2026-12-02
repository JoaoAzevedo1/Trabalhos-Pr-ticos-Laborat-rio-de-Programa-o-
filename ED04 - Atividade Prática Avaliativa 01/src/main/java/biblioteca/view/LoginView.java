package biblioteca.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class LoginView extends JFrame {
    private final JTextField email = new JTextField(24);
    private final JPasswordField senha = new JPasswordField(24);
    private final JButton entrar = new JButton("Entrar");

    public LoginView() {
        super("Conhecimento para Todos - Login");
        var painel = new JPanel(new BorderLayout(0, 12));
        painel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        var campos = new JPanel(new GridLayout(0, 1, 0, 5));
        campos.add(new JLabel("E-mail"));
        campos.add(email);
        campos.add(new JLabel("Senha"));
        campos.add(senha);
        painel.add(campos, BorderLayout.CENTER);
        painel.add(entrar, BorderLayout.SOUTH);
        setContentPane(painel);
        getRootPane().setDefaultButton(entrar);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public String email() {
        return email.getText();
    }

    public char[] senha() {
        return senha.getPassword();
    }

    public void limparSenha() {
        senha.setText("");
    }

    public void aoEntrar(Runnable acao) {
        entrar.addActionListener(evento -> acao.run());
    }

    public void mensagem(String texto, int tipo) {
        JOptionPane.showMessageDialog(this, texto, "Login", tipo);
    }
}
