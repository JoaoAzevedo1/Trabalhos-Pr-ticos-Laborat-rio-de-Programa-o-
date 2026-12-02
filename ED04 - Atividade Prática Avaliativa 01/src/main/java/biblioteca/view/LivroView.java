package biblioteca.view;

import biblioteca.model.Livro;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LivroView extends JPanel {
    public record Campos(String titulo, String autor, String editora, String ano,
                         String isbn, String quantidade) {}

    private final JTextField filtro = new JTextField(18);
    private final JTextField idBusca = new JTextField(5);
    private final JTextField titulo = new JTextField(16);
    private final JTextField autor = new JTextField(16);
    private final JTextField editora = new JTextField(16);
    private final JTextField ano = new JTextField(16);
    private final JTextField isbn = new JTextField(16);
    private final JTextField quantidade = new JTextField(16);
    private final JLabel idSelecionado = new JLabel("Novo livro");
    private final JLabel status = new JLabel(" ");
    private final JButton listar = new JButton("Listar todos");
    private final JButton buscar = new JButton("Pesquisar");
    private final JButton consultar = new JButton("Consultar ID");
    private final JButton novo = new JButton("Novo");
    private final JButton salvar = new JButton("Salvar");
    private final JButton excluir = new JButton("Excluir");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Quantidade"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int coluna) {
            return switch (coluna) {
                case 0, 4, 6 -> Integer.class;
                default -> String.class;
            };
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Livro> livros = List.of();

    public LivroView() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        var busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Título ou autor"));
        busca.add(filtro);
        busca.add(buscar);
        busca.add(new JLabel("ID"));
        busca.add(idBusca);
        busca.add(consultar);
        busca.add(listar);
        add(busca, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        var rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(810, 260));
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(160);
        add(rolagem, BorderLayout.CENTER);

        var rodape = new JPanel(new BorderLayout(0, 6));
        var formulario = new JPanel(new GridLayout(3, 2, 12, 6));
        formulario.add(campo("Título", titulo));
        formulario.add(campo("Autor", autor));
        formulario.add(campo("Editora", editora));
        formulario.add(campo("Ano", ano));
        formulario.add(campo("ISBN", isbn));
        formulario.add(campo("Quantidade", quantidade));
        rodape.add(formulario, BorderLayout.CENTER);
        var acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.add(idSelecionado);
        acoes.add(novo);
        acoes.add(salvar);
        acoes.add(excluir);
        acoes.add(status);
        rodape.add(acoes, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
        excluir.setEnabled(false);
    }

    private JPanel campo(String nome, JTextField entrada) {
        var painel = new JPanel(new BorderLayout(6, 0));
        var rotulo = new JLabel(nome);
        rotulo.setLabelFor(entrada);
        painel.add(rotulo, BorderLayout.WEST);
        painel.add(entrada, BorderLayout.CENTER);
        return painel;
    }

    public void aoListar(Runnable acao) {
        listar.addActionListener(evento -> acao.run());
    }

    public void aoBuscar(Runnable acao) {
        buscar.addActionListener(evento -> acao.run());
        filtro.addActionListener(evento -> acao.run());
    }

    public void aoConsultar(Runnable acao) {
        consultar.addActionListener(evento -> acao.run());
        idBusca.addActionListener(evento -> acao.run());
    }

    public void aoSelecionar(Consumer<Livro> acao) {
        tabela.getSelectionModel().addListSelectionListener(evento -> {
            int linha = tabela.getSelectedRow();
            if (!evento.getValueIsAdjusting() && linha >= 0) {
                acao.accept(livros.get(tabela.convertRowIndexToModel(linha)));
            }
        });
    }

    public void aoNovo(Runnable acao) {
        novo.addActionListener(evento -> acao.run());
    }

    public void aoSalvar(Runnable acao) {
        salvar.addActionListener(evento -> acao.run());
    }

    public void aoExcluir(Runnable acao) {
        excluir.addActionListener(evento -> acao.run());
    }

    public void mostrarLivros(List<Livro> resultado) {
        tabela.clearSelection();
        modelo.setRowCount(0);
        livros = resultado;
        for (Livro livro : livros) {
            modelo.addRow(new Object[]{livro.id(), livro.titulo(), livro.autor(), livro.editora(),
                    livro.anoPublicacao(), livro.isbn(), livro.quantidade()});
        }
    }

    public void preencher(Livro livro) {
        idSelecionado.setText("Livro #" + livro.id());
        titulo.setText(livro.titulo());
        autor.setText(livro.autor());
        editora.setText(livro.editora());
        ano.setText(Integer.toString(livro.anoPublicacao()));
        isbn.setText(livro.isbn());
        quantidade.setText(Integer.toString(livro.quantidade()));
        excluir.setEnabled(true);
    }

    public void limparFormulario() {
        tabela.clearSelection();
        idSelecionado.setText("Novo livro");
        for (JTextField entrada : List.of(titulo, autor, editora, ano, isbn, quantidade)) {
            entrada.setText("");
        }
        excluir.setEnabled(false);
    }

    public Campos campos() {
        return new Campos(titulo.getText(), autor.getText(), editora.getText(), ano.getText(),
                isbn.getText(), quantidade.getText());
    }

    public String filtro() {
        return filtro.getText();
    }

    public String idBusca() {
        return idBusca.getText();
    }

    public void mostrarStatus(String texto) {
        status.setText(texto);
    }

    public void mensagem(String texto, int tipo) {
        JOptionPane.showMessageDialog(this, texto, "Acervo", tipo);
    }

    public boolean confirmarExclusao(int id) {
        return JOptionPane.showConfirmDialog(this, "Excluir o livro #" + id + " do acervo?",
                "Excluir livro", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
