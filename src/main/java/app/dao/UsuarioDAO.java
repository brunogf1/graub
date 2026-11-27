package app.dao;

import app.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import app.Database;

/** DAO de usuários: concentra consultas e gravações da tabela usuario. */
public class UsuarioDAO {
    public boolean existePorEmail(String email) throws SQLException {
        try (Connection conexao = Database.conectar();
             PreparedStatement consulta = conexao.prepareStatement("SELECT 1 FROM usuario WHERE email=?")) {
            consulta.setString(1, email);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public void inserir(String nome, String email, String senhaHash) throws SQLException {
        String sql = "INSERT INTO usuario(nome,email,senha) VALUES(?,?,?)";
        try (Connection conexao = Database.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome);
            comando.setString(2, email);
            comando.setString(3, senhaHash);
            comando.executeUpdate();
        }
    }

    public Usuario autenticar(String email, String senhaHash) throws SQLException {
        String sql = "SELECT id,nome,email FROM usuario WHERE email=? AND senha=?";
        try (Connection conexao = Database.conectar(); PreparedStatement consulta = conexao.prepareStatement(sql)) {
            consulta.setString(1, email);
            consulta.setString(2, senhaHash);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next()
                        ? new Usuario(resultado.getLong("id"), resultado.getString("nome"), resultado.getString("email"))
                        : null;
            }
        }
    }
}
