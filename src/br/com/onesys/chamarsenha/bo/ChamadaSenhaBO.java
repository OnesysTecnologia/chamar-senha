package br.com.onesys.chamarsenha.bo;

import br.com.onesys.chamarsenha.dao.ChamadaSenhaDAO;
import br.com.onesys.chamarsenha.dto.ChamadaSenhaDTO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChamadaSenhaBO {

    private static final int QUANTIDADE_ULTIMAS_SENHAS = 3;

    private final ChamadaSenhaDAO chamadaSenhaDAO = new ChamadaSenhaDAO();

    public EstadoSenhas carregarEstado() throws SQLException {
        Optional<ChamadaSenhaDTO> senhaAberta = chamadaSenhaDAO.buscarSenhaAbertaAtual();
        List<Integer> ultimasFechadas = chamadaSenhaDAO.buscarUltimasSenhasFechadas(QUANTIDADE_ULTIMAS_SENHAS);
        return new EstadoSenhas(senhaAberta.orElse(null), normalizarUltimasSenhas(ultimasFechadas));
    }

    public Optional<ChamadaSenhaDTO> chamarSenha(int codigoSenhaAberta, int numeroSenha) throws SQLException {
        if (numeroSenha < 1 || numeroSenha > 99) {
            return Optional.empty();
        }

        LocalDateTime agora = LocalDateTime.now();
        Optional<ChamadaSenhaDTO> senha = chamadaSenhaDAO.buscarSenhaAbertaPorNumero(
                numeroSenha,
                agora.toLocalDate()
        );
        if (senha.isEmpty()) {
            return Optional.empty();
        }

        if (codigoSenhaAberta > 0) {
            chamadaSenhaDAO.fecharSenha(codigoSenhaAberta, agora);
        }
        return senha;
    }

    private List<Integer> normalizarUltimasSenhas(List<Integer> ultimasFechadas) {
        List<Integer> senhas = new ArrayList<>(ultimasFechadas);
        while (senhas.size() < QUANTIDADE_ULTIMAS_SENHAS) {
            senhas.add(0);
        }
        return senhas;
    }

    public static final class EstadoSenhas {
        private final ChamadaSenhaDTO senhaAberta;
        private final List<Integer> ultimasFechadas;

        public EstadoSenhas(ChamadaSenhaDTO senhaAberta, List<Integer> ultimasFechadas) {
            this.senhaAberta = senhaAberta;
            this.ultimasFechadas = ultimasFechadas;
        }

        public ChamadaSenhaDTO getSenhaAberta() {
            return senhaAberta;
        }

        public List<Integer> getUltimasFechadas() {
            return ultimasFechadas;
        }
    }
}
