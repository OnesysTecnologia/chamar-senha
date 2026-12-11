import br.com.onesys.chamarsenha.utils.ApplicationBootstrap;

import javax.swing.*;

void main() {
    SwingUtilities.invokeLater(() -> {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            ApplicationBootstrap.iniciar();
        } catch (Exception e) {
            ApplicationBootstrap.exibirErroInicializacao(e);
        }
    });
}
