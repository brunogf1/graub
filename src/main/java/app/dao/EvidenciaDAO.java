package app.dao;

import app.Database;
import app.Evidencia;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO de evidências: salva anexos e acessa o histórico persistido de cada chamado. */
public class EvidenciaDAO {
    public boolean existe(long chamadoId, String etapa, String tipo) throws SQLException {
        String sql = "SELECT 1 FROM evidencia WHERE id_chamado=? AND etapa=? AND tipo=?";
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setLong(1, chamadoId);
            consulta.setString(2, etapa);
            consulta.setString(3, tipo);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public List<Evidencia> listarPorChamado(long chamadoId) throws SQLException {
        String sql = "SELECT e.id,e.etapa,e.tipo,e.descricao,e.caminho_arquivo,u.nome,e.data_registro "
                + "FROM evidencia e LEFT JOIN usuario u ON u.id=e.id_usuario "
                + "WHERE e.id_chamado=? ORDER BY e.data_registro";
        List<Evidencia> evidencias = new ArrayList<>();
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setLong(1, chamadoId);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    evidencias.add(new Evidencia(resultado.getLong("id"), resultado.getString("etapa"),
                            resultado.getString("tipo"), resultado.getString("descricao"),
                            resultado.getString("caminho_arquivo"), resultado.getString("nome"),
                            resultado.getTimestamp("data_registro").toLocalDateTime()));
                }
            }
        }
        return evidencias;
    }

    public void inserir(long chamadoId, String etapa, String tipo, String descricao,
                        Path arquivo, long usuarioId) throws SQLException, IOException {
        String caminhoSalvo = copiarAnexo(chamadoId, arquivo);
        String sql = "INSERT INTO evidencia(id_chamado,etapa,tipo,descricao,caminho_arquivo,id_usuario) VALUES(?,?,?,?,?,?)";
        try (Connection conexao = Database.conectar(); PreparedStatement inclusao = conexao.prepareStatement(sql)) {
            inclusao.setLong(1, chamadoId);
            inclusao.setString(2, etapa);
            inclusao.setString(3, tipo);
            inclusao.setString(4, descricao);
            inclusao.setString(5, caminhoSalvo);
            inclusao.setLong(6, usuarioId);
            inclusao.executeUpdate();
        }
    }

    private String copiarAnexo(long chamadoId, Path arquivo) throws IOException {
        if (arquivo == null) return null;
        Path pasta = Path.of("data", "anexos");
        Files.createDirectories(pasta);
        Path destino = pasta.resolve(chamadoId + "-" + System.currentTimeMillis() + "-" + arquivo.getFileName());
        Files.copy(arquivo, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino.toString();
    }
}
