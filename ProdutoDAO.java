import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável pelas operações de acesso aos dados da tabela produto.
 */
public class ProdutoDAO {
    /** Insere um novo produto no banco de dados. */
    public void inserir(Produto p) throws SQLException {
        String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getEstoque());
            ps.executeUpdate();
        }
    }

    /** Retorna todos os produtos ordenados pelo código. */
    public List<Produto> listar() throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto ORDER BY codigo";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto p = new Produto(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("descricao"),
                    rs.getDouble("preco"),
                    rs.getInt("estoque")
                );
                lista.add(p);
            }
        }
        return lista;
    }

    /** Atualiza os dados de um produto existente e retorna o número de linhas afetadas. */
    public int atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ? WHERE id = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getId());
            return ps.executeUpdate();
        }
    }

    /** Remove um produto pelo identificador e retorna o número de linhas excluídas. */
    public int excluir(int id) throws SQLException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /** Busca e retorna um produto pelo seu código, ou null quando não encontrado. */
    public Produto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto WHERE codigo = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque"));
                }
            }
        }
        return null;
    }

    /** Lista os produtos cujo estoque seja inferior ao limite informado. */
    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto "
                + "WHERE estoque < ? ORDER BY estoque ASC";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque")));
                }
            }
        }
        return lista;
    }

    /** Calcula o valor total do estoque multiplicando preço pela quantidade disponível. */
    public double valorTotalEstoque() throws SQLException {
        String sql = "SELECT SUM(preco * estoque) AS total FROM produto";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble("total");
        }
        return 0;
    }

    /** Busca produtos cuja descrição contenha o trecho informado. */
    public List<Produto> buscarPorDescricao(String trecho) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto "
                + "WHERE descricao LIKE ? ORDER BY codigo";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            // Os caracteres % permitem localizar o trecho em qualquer parte da descrição.
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque")));
                }
            }
        }
        return lista;
    }

}
