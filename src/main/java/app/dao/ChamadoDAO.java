package app.dao;

import app.Chamado;
import app.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO de chamados: faz a persistência e a busca dos registros, sem decidir regras de negócio. */
public class ChamadoDAO {
    public List<Chamado> listar(String busca) throws SQLException {
        String sql = "SELECT id,numero,titulo,descricao,responsavel,status FROM chamado "
                + "WHERE (?='' OR numero LIKE ?) ORDER BY data_abertura DESC";
        List<Chamado> chamados = new ArrayList<>();
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setString(1, busca);
            consulta.setString(2, "%" + busca + "%");
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) chamados.add(mapear(resultado));
            }
        }
        return chamados;
    }

    public Chamado buscarPorNumero(String numero) throws SQLException {
        String sql = "SELECT id,numero,titulo,descricao,responsavel,status FROM chamado WHERE numero=?";
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setString(1, numero);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public Chamado buscarPorId(long id) throws SQLException {
        String sql = "SELECT id,numero,titulo,descricao,responsavel,status FROM chamado WHERE id=?";
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setLong(1, id);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public void salvar(Chamado chamado, long usuarioId) throws SQLException {
        boolean novo = chamado.id() == 0;
        String sql = novo
                ? "INSERT INTO chamado(numero,titulo,descricao,responsavel,status,id_usuario) VALUES(?,?,?,?,'Aberto',?)"
                : "UPDATE chamado SET numero=?,titulo=?,descricao=?,responsavel=? WHERE id=?";
        try (Connection conexao = Database.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, chamado.numero());
            comando.setString(2, chamado.titulo());
            comando.setString(3, chamado.descricao());
            comando.setString(4, chamado.responsavel());
            comando.setLong(5, novo ? usuarioId : chamado.id());
            comando.executeUpdate();
        }
    }

    public void excluir(long id) throws SQLException {
        try (Connection conexao = Database.conectar();
             PreparedStatement comando = conexao.prepareStatement("DELETE FROM chamado WHERE id=?")) {
            comando.setLong(1, id);
            comando.executeUpdate();
        }
    }

    public void atualizarStatus(long id, String status) throws SQLException {
        try (Connection conexao = Database.conectar();
             PreparedStatement comando = conexao.prepareStatement(
                     "UPDATE chamado SET status=? WHERE id=? AND status<>'Concluído'")) {
            comando.setString(1, status);
            comando.setLong(2, id);
            comando.executeUpdate();
        }
    }

    private Chamado mapear(ResultSet resultado) throws SQLException {
        return new Chamado(resultado.getLong("id"), resultado.getString("numero"),
                resultado.getString("titulo"), resultado.getString("descricao"),
                resultado.getString("responsavel"), resultado.getString("status"), 0, "");
    }
}
