package br.com.onesys.chamarsenha.utils;

import br.com.onesys.chamarsenha.ui.ChamarSenhaUI;
import br.com.onesys.chamarsenha.ui.DatabaseConfigUI;

import javax.swing.*;
import java.sql.SQLException;

public final class ApplicationBootstrap {

    private ApplicationBootstrap() {
    }

    public static void iniciar() {
        while (true) {
            try {
                if (!Conexao.getDatabaseConfig().hasValidConfig()) {
                    throw new SQLException(
                            "Arquivo de configuração do banco não encontrado ou inválido.\n"
                                    + "Informe as credenciais para continuar.");
                }
                Conexao.validarConexaoAtual();
                new ChamarSenhaUI().setVisible(true);
                return;
            } catch (SQLException e) {
                DatabaseConfigUI configUI = new DatabaseConfigUI(null, Conexao.formatarErroConexao(e));
                configUI.setVisible(true);
                if (!configUI.isSalvoComSucesso()) {
                    System.exit(0);
                }
            } catch (Exception e) {
                exibirErroInicializacao(e);
                return;
            }
        }
    }

    public static void exibirErroInicializacao(Exception e) {
        JOptionPane.showMessageDialog(
                null,
                e.getMessage() == null ? e.toString() : e.getMessage(),
                "Erro na inicialização",
                JOptionPane.ERROR_MESSAGE
        );
        System.exit(1);
    }
}
