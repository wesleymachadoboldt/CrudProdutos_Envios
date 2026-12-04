import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Tela gráfica responsável pelo cadastro de produtos.
public class TelaProdutos extends JFrame {
    // Componentes do formulário e dos comandos.
    private final JLabel lblTitulo = new JLabel("Cadastro de Produtos - Empresa A");
    private final JLabel lblCodigo = new JLabel("Código:");
    private final JTextField txtCodigo = new JTextField();
    private final JLabel lblDescricao = new JLabel("Descrição:");
    private final JTextField txtDescricao = new JTextField();
    private final JLabel lblPreco = new JLabel("Preço (R$):");
    private final JTextField txtPreco = new JTextField();
    private final JLabel lblEstoque = new JLabel("Estoque:");
    private final JTextField txtEstoque = new JTextField();
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnAlterar = new JButton("Alterar");
    private final JButton btnExcluir = new JButton("Excluir");
    private final JButton btnLimpar = new JButton("Limpar");

    // Modelo e tabela usados para listar os produtos.
    private final String[] colunas = {"ID", "Código", "Descrição", "Preço", "Estoque"};
    private final DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JScrollPane rolagem = new JScrollPane(tabela);
    private final ProdutoDAO dao = new ProdutoDAO();
    private int idSelecionado = 0;

    // Configura a janela, seus componentes e os eventos.
    public TelaProdutos() {
        setTitle("Cadastro de Produtos");
        setSize(640, 430);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Define o tamanho e a posição dos componentes.
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setBounds(20, 15, 590, 25);
        lblCodigo.setBounds(20, 55, 90, 25);
        txtCodigo.setBounds(110, 55, 120, 25);
        lblDescricao.setBounds(250, 55, 80, 25);
        txtDescricao.setBounds(330, 55, 270, 25);
        lblPreco.setBounds(20, 90, 90, 25);
        txtPreco.setBounds(110, 90, 120, 25);
        lblEstoque.setBounds(250, 90, 80, 25);
        txtEstoque.setBounds(330, 90, 120, 25);
        btnSalvar.setBounds(20, 130, 100, 30);
        btnAlterar.setBounds(130, 130, 100, 30);
        btnExcluir.setBounds(240, 130, 100, 30);
        btnLimpar.setBounds(350, 130, 100, 30);
        rolagem.setBounds(20, 175, 580, 185);

        // Adiciona os componentes à janela.
        add(lblTitulo); add(lblCodigo); add(txtCodigo); add(lblDescricao); add(txtDescricao);
        add(lblPreco); add(txtPreco); add(lblEstoque); add(txtEstoque);
        add(btnSalvar); add(btnAlterar); add(btnExcluir); add(btnLimpar); add(rolagem);

        // Ajusta a largura das colunas da tabela.
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(270);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);

        // Associa os comandos aos métodos correspondentes.
        btnSalvar.addActionListener(e -> salvar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selecionar();
        });
        carregarTabela();
    }

    // Recarrega os produtos existentes na tabela.
    private void carregarTabela() {
        try {
            modelo.setRowCount(0);
            List<Produto> produtos = dao.listar();
            for (Produto p : produtos) {
                modelo.addRow(new Object[] {
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    String.format(java.util.Locale.US, "%.2f", p.getPreco()), p.getEstoque()
                });
            }
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    // Copia os dados da linha selecionada para os campos do formulário.
    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            idSelecionado = (int) modelo.getValueAt(linha, 0);
            txtCodigo.setText(modelo.getValueAt(linha, 1).toString());
            txtCodigo.setEditable(false);
            txtDescricao.setText(modelo.getValueAt(linha, 2).toString());
            txtPreco.setText(modelo.getValueAt(linha, 3).toString());
            txtEstoque.setText(modelo.getValueAt(linha, 4).toString());
        }
    }

    // Valida os campos e cria o objeto Produto correspondente.
    private Produto lerCampos() {
        String codigo = txtCodigo.getText().trim();
        String descricao = txtDescricao.getText().trim();
        try {
            double preco = Double.parseDouble(txtPreco.getText().trim().replace(" ,", "."));
            int estoque = Integer.parseInt(txtEstoque.getText().trim());
            if (codigo.isEmpty() || codigo.length() > 10 || descricao.isEmpty()
                    || descricao.length() > 100 || preco < 0 || estoque < 0) {
                JOptionPane.showMessageDialog(this,
                    "Informe código (até 10 caracteres), descrição (até 100), preço e estoque válidos.");
                return null;
            }
            return new Produto(idSelecionado, codigo, descricao, preco, estoque);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço e estoque devem ser números válidos.");
            return null;
        }
    }

    // Insere um novo produto no banco de dados.
    private void salvar() {
        if (idSelecionado != 0) {
            JOptionPane.showMessageDialog(this, "Clique em Limpar antes de cadastrar um novo produto.");
            return;
        }
        Produto p = lerCampos();
        if (p == null) return;
        try {
            dao.inserir(p);
            carregarTabela();
            limpar();
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    // Atualiza os dados do produto selecionado.
    private void alterar() {
        if (idSelecionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return;
        }
        Produto p = lerCampos();
        if (p == null) return;
        try {
            if (dao.atualizar(p) > 0) carregarTabela();
            else JOptionPane.showMessageDialog(this, "Produto não encontrado.");
            limpar();
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    // Solicita confirmação e exclui o produto selecionado.
    private void excluir() {
        if (idSelecionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
            "Excluir o produto " + txtCodigo.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            try {
                if (dao.excluir(idSelecionado) > 0) carregarTabela();
                else JOptionPane.showMessageDialog(this, "Produto não encontrado.");
                limpar();
            } catch (SQLException e) {
                mostrarErro(e);
            }
        }
    }

    // Limpa o formulário e prepara a tela para um novo cadastro.
    private void limpar() {
        idSelecionado = 0;
        txtCodigo.setEditable(true);
        txtCodigo.setText("");
        txtDescricao.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        tabela.clearSelection();
        txtCodigo.requestFocus();
    }

    // Exibe mensagens de erro relacionadas ao banco de dados.
    private void mostrarErro(SQLException e) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados:\n" + e.getMessage());
    }

    // Inicia a interface gráfica da aplicação.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaProdutos().setVisible(true));
    }
}
