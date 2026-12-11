package br.com.onesys.chamarsenha.ui;

import br.com.onesys.chamarsenha.utils.Conexao;
import br.com.onesys.chamarsenha.utils.DatabaseConfig;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfigUI extends JDialog {
    private static final Color FUNDO = new Color(0x3c3f41);
    private static final Color CAMPO_FUNDO = new Color(0x59636c);
    private static final Color TEXTO = Color.BLACK;

    private final JTextField txtHost = criarCampoTexto();
    private final JTextField txtPorta = criarCampoTexto();
    private final JTextField txtUsuario = criarCampoTexto();
    private final JPasswordField txtSenha = criarCampoSenha();
    private final JTextField txtBanco = criarCampoTexto();
    private final JTextField txtCaixa = criarCampoTexto();
    private final JLabel lblMensagem = new JLabel(" ");
    private final DatabaseConfig databaseConfig = new DatabaseConfig();

    private boolean salvoComSucesso;

    public DatabaseConfigUI(Window owner, String mensagemInicial) {
        super(owner, "Configuração do Banco de Dados", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(owner == null ? DISPOSE_ON_CLOSE : DISPOSE_ON_CLOSE);
        configurarInterface(mensagemInicial);
        carregarCampos();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    public boolean isSalvoComSucesso() {
        return salvoComSucesso;
    }

    private void configurarInterface(String mensagemInicial) {
        getContentPane().setBackground(FUNDO);
        setResizable(false);

        JLabel lblTitulo = new JLabel("Configuração do Banco de Dados");
        lblTitulo.setForeground(TEXTO);
        lblTitulo.setFont(new Font("Source Sans 3", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        lblMensagem.setForeground(new Color(0xffb86c));
        lblMensagem.setFont(new Font("Source Sans 3", Font.PLAIN, 13));
        if (mensagemInicial != null && !mensagemInicial.isBlank()) {
            lblMensagem.setText("<html>" + mensagemInicial.replace("\n", "<br>") + "</html>");
        }

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 12);

        adicionarCampo(formulario, gbc, "Host:", txtHost);
        adicionarCampo(formulario, gbc, "Porta:", txtPorta);
        adicionarCampo(formulario, gbc, "Usuário:", txtUsuario);
        adicionarCampo(formulario, gbc, "Senha:", txtSenha);
        adicionarCampo(formulario, gbc, "Banco:", txtBanco);
        adicionarCampo(formulario, gbc, "Caixa:", txtCaixa);

        JLabel lblArquivo = new JLabel("Arquivo: " + databaseConfig.getConfigFilePath());
        lblArquivo.setForeground(new Color(0xcccccc));
        lblArquivo.setFont(new Font("Source Sans 3", Font.PLAIN, 12));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        JButton btnTestar = criarBotao("Testar conexão");
        JButton btnSalvar = criarBotao("Salvar");
        JButton btnCancelar = criarBotao("Cancelar");
        botoes.add(btnTestar);
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);

        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        painel.add(lblTitulo);
        painel.add(Box.createVerticalStrut(12));
        painel.add(lblMensagem);
        painel.add(Box.createVerticalStrut(12));
        painel.add(formulario);
        painel.add(Box.createVerticalStrut(12));
        painel.add(lblArquivo);
        painel.add(Box.createVerticalStrut(16));
        painel.add(botoes);
        add(painel);

        btnTestar.addActionListener(e -> testarConexao());
        btnSalvar.addActionListener(e -> salvarConfiguracao());
        btnCancelar.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnSalvar);
    }

    private void adicionarCampo(JPanel formulario, GridBagConstraints gbc, String rotulo, JComponent campo) {
        JLabel label = new JLabel(rotulo);
        label.setForeground(TEXTO);
        label.setFont(new Font("Source Sans 3", Font.PLAIN, 14));
        label.setPreferredSize(new Dimension(90, 28));

        gbc.gridx = 0;
        formulario.add(label, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        campo.setPreferredSize(new Dimension(280, 32));
        formulario.add(campo, gbc);

        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
    }

    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        estilizarCampo(campo);
        return campo;
    }

    private JPasswordField criarCampoSenha() {
        JPasswordField campo = new JPasswordField();
        estilizarCampo(campo);
        return campo;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setBackground(CAMPO_FUNDO);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setFont(new Font("Source Sans 3", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(CAMPO_FUNDO);
        botao.setForeground(TEXTO);
        botao.setFocusPainted(false);
        botao.setFont(new Font("Source Sans 3", Font.PLAIN, 14));
        botao.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return botao;
    }

    private void carregarCampos() {
        Properties props = databaseConfig.loadConfigParaEdicao();
        txtHost.setText(props.getProperty("db.host", "127.0.0.1"));
        txtPorta.setText(props.getProperty("db.port", "3306"));
        txtUsuario.setText(props.getProperty("db.username", ""));
        txtSenha.setText(props.getProperty("db.password", ""));
        txtBanco.setText(props.getProperty("db.name", DatabaseConfig.DEFAULT_DB_NAME));
        txtCaixa.setText(props.getProperty("db.caixa", "001"));
    }

    private void testarConexao() {
        if (!validarCamposObrigatorios()) {
            return;
        }

        try {
            Conexao.validarConexao(
                    txtHost.getText(),
                    txtPorta.getText(),
                    txtUsuario.getText(),
                    new String(txtSenha.getPassword()),
                    txtBanco.getText()
            );
            exibirMensagem("Conexão realizada com sucesso.", new Color(0x98c379));
        } catch (SQLException e) {
            exibirMensagem(Conexao.formatarErroConexao(e), new Color(0xff6b6b));
        }
    }

    private void salvarConfiguracao() {
        if (!validarCamposObrigatorios()) {
            return;
        }

        try {
            databaseConfig.salvarConfig(
                    txtHost.getText(),
                    txtPorta.getText(),
                    txtUsuario.getText(),
                    new String(txtSenha.getPassword()),
                    txtBanco.getText(),
                    txtCaixa.getText()
            );
            Conexao.validarConexaoAtual();
            salvoComSucesso = true;
            dispose();
        } catch (IOException e) {
            exibirMensagem("Não foi possível salvar o arquivo de configuração.\n" + e.getMessage(), new Color(0xff6b6b));
        } catch (SQLException e) {
            exibirMensagem(Conexao.formatarErroConexao(e), new Color(0xff6b6b));
        }
    }

    private boolean validarCamposObrigatorios() {
        if (txtUsuario.getText().trim().isEmpty()) {
            exibirMensagem("Informe o usuário do banco de dados.", new Color(0xffb86c));
            txtUsuario.requestFocusInWindow();
            return false;
        }
        if (txtBanco.getText().trim().isEmpty()) {
            exibirMensagem("Informe o nome do banco de dados.", new Color(0xffb86c));
            txtBanco.requestFocusInWindow();
            return false;
        }
        if (txtSenha.getPassword().length == 0) {
            exibirMensagem("Informe a senha do banco de dados.", new Color(0xffb86c));
            txtSenha.requestFocusInWindow();
            return false;
        }
        return true;
    }

    private void exibirMensagem(String mensagem, Color cor) {
        lblMensagem.setForeground(cor);
        lblMensagem.setText("<html>" + mensagem.replace("\n", "<br>") + "</html>");
    }
}