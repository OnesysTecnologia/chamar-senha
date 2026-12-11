package br.com.onesys.chamarsenha.dao;

import br.com.onesys.chamarsenha.utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class RegistroEmpresaDAO {

    public Optional<String> buscarNomeFantasia() throws SQLException {
        String sql = "SELECT nome_fantasia FROM registro_empresa ORDER BY codigo ASC LIMIT 1";

        try (Connection conn = Conexao.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            String nomeFantasia = rs.getString("nome_fantasia");
            if (nomeFantasia == null || nomeFantasia.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(nomeFantasia.trim());
        }
    }
}