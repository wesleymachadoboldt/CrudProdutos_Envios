import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {
    public static Connection getConexao() throws SQLException {
        Properties config = new Properties();

        try (FileInputStream arquivo = new FileInputStream("db.properties")) {
            config.load(arquivo);
        } catch (IOException e) {
            throw new SQLException("Arquivo db.properties não encontrado na pasta do projeto.", e);
        }

        String url = config.getProperty("url");
        String usuario = config.getProperty("usuario");
        String senha = config.getProperty("senha");

        if (url == null || url.isBlank()) {
            throw new SQLException("A propriedade 'url' não foi definida no db.properties.");
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}