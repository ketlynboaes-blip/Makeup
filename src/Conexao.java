import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver SQLite não encontrado. Verifique lib/sqlite-jdbc.jar no classpath.",
                    e);
        }

        File arquivo = new File("sistema.db");
        String url = "jdbc:sqlite:" + arquivo.getAbsolutePath().replace('\\', '/');
        return DriverManager.getConnection(url);
    }
}
