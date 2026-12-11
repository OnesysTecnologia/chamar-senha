package br.com.onesys.chamarsenha.dto;

import java.time.LocalDateTime;

public class ChamadaSenhaDTO {

    public static final String SITUACAO_ABERTO = "ABERTO";
    public static final String SITUACAO_FECHADO = "FECHADO";

    private int codigo;
    private int numeroSenha;
    private LocalDateTime horarioTermino;
    private String situacao = SITUACAO_ABERTO;

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getNumeroSenha() {
        return numeroSenha;
    }

    public void setNumeroSenha(int numeroSenha) {
        this.numeroSenha = numeroSenha;
    }

    public LocalDateTime getHorarioTermino() {
        return horarioTermino;
    }

    public void setHorarioTermino(LocalDateTime horarioTermino) {
        this.horarioTermino = horarioTermino;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
}
