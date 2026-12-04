import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {
    public static void main(String[] args) {
        try (Connection conexao = Conexao.getConexao()) {
            if (conexao.isValid(2)) {
                System.out.println("Conectado ao banco empresa_a!");
            } else {
                System.out.println("Falha na conexão: conexão inválida.");
            }
        } catch (SQLException e) {
            System.out.println("Falha na conexão: " + e.getMessage());
        }
    }
}
