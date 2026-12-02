package biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;

public class MenuPrincipalView extends JFrame {
    private final JButton acervo = new JButton("Gerenciar livros");
    private final JButton sair = new JButton("Sair");

    public MenuPrincipalView(String nome, LivroView livros) {
        super("Biblioteca Conhecimento para Todos");
        var barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Usuário: " + nome));
        barra.add(acervo);
        barra.add(sair);
        add(barra, BorderLayout.NORTH);
        add(livros, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    public void aoGerenciarLivros(Runnable acao) {
        acervo.addActionListener(evento -> acao.run());
    }

    public void aoSair(Runnable acao) {
        sair.addActionListener(evento -> acao.run());
    }
}
