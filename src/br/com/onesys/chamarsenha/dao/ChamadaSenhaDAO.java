package br.com.onesys.chamarsenha.dao;

import br.com.onesys.chamarsenha.dto.ChamadaSenhaDTO;
import br.com.onesys.chamarsenha.utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChamadaSenhaDAO {

    public Optional<ChamadaSenhaDTO> buscarSenhaAbertaPorNumero(int numeroSenha, LocalDate data) throws SQLException {
        String sql = "SELECT codigo, numero_senha, situacao "
                + "FROM chamadas_senhas "
                + "WHERE numero_senha = ? "
                + "AND data = ? "
                + "AND horario_termino IS NULL "
                + "AND situacao = ? "
                + "ORDER BY horario_pedido ASC, codigo ASC "
                + "LIMIT 1";

        try (Connection conn = Conexao.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, numeroSenha);
            stmt.setDate(2, java.sql.Date.valueOf(data));
            stmt.setString(3, ChamadaSenhaDTO.SITUACAO_ABERTO);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapearSenhaAberta(rs));
            }
        }
    }

    public Optional<ChamadaSenhaDTO> buscarSenhaAbertaAtual() throws SQLException {
        String sql = "SELECT codigo, numero_senha, situacao "
                + "FROM chamadas_senhas "
                + "WHERE data = CURDATE() "
                + "AND horario_termino IS NULL "
                + "AND situacao = ? "
                + "ORDER BY codigo ASC "
                + "LIMIT 1";

        try (Connection conn = Conexao.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ChamadaSenhaDTO.SITUACAO_ABERTO);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapearSenhaAberta(rs));
            }
        }
    }

    public List<Integer> buscarUltimasSenhasFechadas(int limite) throws SQLException {
        String sql = "SELECT numero_senha "
                + "FROM chamadas_senhas "
                + "WHERE data = CURDATE() "
                + "AND situacao = ? "
                + "ORDER BY horario_termino DESC, codigo DESC "
                + "LIMIT ?";

        List<Integer> senhas = new ArrayList<>();
        try (Connection conn = Conexao.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ChamadaSenhaDTO.SITUACAO_FECHADO);
            stmt.setInt(2, limite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    senhas.add(rs.getInt("numero_senha"));
                }
            }
        }
        return senhas;
    }

    public void fecharSenha(int codigo, LocalDateTime horarioTermino) throws SQLException {
        String sql = "UPDATE chamadas_senhas "
                + "SET horario_termino = ?, situacao = ? "
                + "WHERE codigo = ?";

        try (Connection conn = Conexao.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(horarioTermino));
            stmt.setString(2, ChamadaSenhaDTO.SITUACAO_FECHADO);
            stmt.setInt(3, codigo);
            stmt.executeUpdate();
        }
    }

    private ChamadaSenhaDTO mapearSenhaAberta(ResultSet rs) throws SQLException {
        ChamadaSenhaDTO dto = new ChamadaSenhaDTO();
        dto.setCodigo(rs.getInt("codigo"));
        dto.setNumeroSenha(rs.getInt("numero_senha"));
        dto.setSituacao(rs.getString("situacao"));
        return dto;
    }
}
