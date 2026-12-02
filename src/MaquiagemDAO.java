import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaquiagemDAO {

    public void criarTabela() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS maquiagem ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "marca TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "cor TEXT NOT NULL, "
                + "quantidade_estoque INTEGER NOT NULL, "
                + "preco REAL NOT NULL, "
                + "data_validade TEXT NOT NULL)";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.executeUpdate();
        }
    }

    public void cadastrar(Maquiagem maquiagem) throws SQLException {
        String sql = "INSERT INTO maquiagem "
                + "(nome, marca, tipo, cor, quantidade_estoque, preco, data_validade) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherComando(comando, maquiagem);
            comando.executeUpdate();
        }
    }

    public List<Maquiagem> listar() throws SQLException {
        String sql = "SELECT id, nome, marca, tipo, cor, quantidade_estoque, preco, data_validade "
                + "FROM maquiagem ORDER BY id";
        List<Maquiagem> lista = new ArrayList<Maquiagem>();

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                Maquiagem maquiagem = new Maquiagem(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("marca"),
                        resultado.getString("tipo"),
                        resultado.getString("cor"),
                        resultado.getInt("quantidade_estoque"),
                        resultado.getDouble("preco"),
                        Date.valueOf(resultado.getString("data_validade")));
                lista.add(maquiagem);
            }
        }

        return lista;
    }

    public boolean atualizar(Maquiagem maquiagem) throws SQLException {
        String sql = "UPDATE maquiagem SET "
                + "nome = ?, marca = ?, tipo = ?, cor = ?, "
                + "quantidade_estoque = ?, preco = ?, data_validade = ? "
                + "WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherComando(comando, maquiagem);
            comando.setInt(8, maquiagem.getId());
            return comando.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM maquiagem WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        }
    }

    private void preencherComando(PreparedStatement comando, Maquiagem maquiagem) throws SQLException {
        comando.setString(1, maquiagem.getNome());
        comando.setString(2, maquiagem.getMarca());
        comando.setString(3, maquiagem.getTipo());
        comando.setString(4, maquiagem.getCor());
        comando.setInt(5, maquiagem.getQuantidadeEstoque());
        comando.setDouble(6, maquiagem.getPreco());
        comando.setString(7, maquiagem.getDataValidade().toString());
    }
}
