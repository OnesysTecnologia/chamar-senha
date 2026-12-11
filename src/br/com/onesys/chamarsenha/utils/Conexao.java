package br.com.onesys.chamarsenha.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexao {
    public static String USUARIO;
    public static String SENHA;
    public static String PORTA;
    public static String IP;
    public static String BANCO;
    public static String URL;
    public static String DRIVER;

    private static final DatabaseConfig DATABASE_CONFIG = new DatabaseConfig();

    private Conexao() {
    }

    public static void prepararConfiguracaoJdbc() throws SQLException {
        carregarParametrosConexao();
        montarUrlEDriver();
    }

    public static void validarConexaoAtual() throws SQLException {
        prepararConfiguracaoJdbc();
        validarConexao(IP, PORTA, USUARIO, SENHA, BANCO);
    }

    public static void validarConexao(String host, String port, String usuario, String senha, String banco)
            throws SQLException {
        String hostNormalizado = host == null || host.isBlank() ? "127.0.0.1" : host.trim();
        if ("localhost".equalsIgnoreCase(hostNormalizado)) {
            hostNormalizado = "127.0.0.1";
        }
        String portaNormalizada = port == null || port.isBlank() ? "3306" : port.trim();
        String bancoNormalizado = DatabaseConfig.normalizeDatabaseName(banco);

        String url = "jdbc:mysql://" + hostNormalizado + ":" + portaNormalizada + "/" + bancoNormalizado
                + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String driver = "com.mysql.cj.jdbc.Driver";

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException cnfe) {
            throw new SQLException("Driver JDBC não encontrado: " + driver, cnfe);
        }

        try (Connection conn = DriverManager.getConnection(url, usuario, senha)) {
            // conexão estabelecida com sucesso
        }
    }

    public static Connection abrir() throws SQLException {
        try {
            prepararConfiguracaoJdbc();
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new SQLException("Erro inesperado ao abrir conexão: " + e.getMessage(), e);
        }
    }

    public static DatabaseConfig getDatabaseConfig() {
        return DATABASE_CONFIG;
    }

    public static String formatarErroConexao(Throwable erro) {
        if (erro == null) {
            return "Erro desconhecido ao conectar ao banco de dados.";
        }

        String mensagemTecnica = mensagemCompleta(erro);
        if (isDriverNaoEncontrado(mensagemTecnica)) {
            return "Driver JDBC do MySQL não encontrado.\n\n"
                    + "Verifique se o arquivo lib/mysql-connector-j-9.5.0.jar está incluído "
                    + "no classpath do projeto.";
        }

        if (isAcessoRemotoNegado(mensagemTecnica)) {
            String host = resolverHostParaMensagem();
            String porta = resolverPortaParaMensagem();
            return "O servidor MySQL em " + host + ":" + porta
                    + " recusou a conexão desta máquina.\n\n"
                    + "Verifique permissões do usuário MySQL para conexões remotas.\n\n"
                    + "Detalhe: " + mensagemTecnica;
        }

        if (isFalhaComunicacao(mensagemTecnica)) {
            String host = resolverHostParaMensagem();
            String porta = resolverPortaParaMensagem();
            return "Não foi possível conectar ao MySQL em " + host + ":" + porta + ".\n\n"
                    + "Verifique se o serviço MySQL está em execução e se as credenciais em "
                    + DATABASE_CONFIG.getConfigFilePath() + " estão corretas.";
        }

        return mensagemTecnica;
    }

    private static String resolverHostParaMensagem() {
        if (IP != null && !IP.isBlank()) {
            return IP.trim();
        }

        if (DATABASE_CONFIG.hasValidConfig()) {
            Properties config = DATABASE_CONFIG.loadConfig();
            String host = config.getProperty("db.host", "127.0.0.1");
            return host == null || host.isBlank() ? "127.0.0.1" : host.trim();
        }

        return "127.0.0.1";
    }

    private static String resolverPortaParaMensagem() {
        if (PORTA != null && !PORTA.isBlank()) {
            return PORTA.trim();
        }

        if (DATABASE_CONFIG.hasValidConfig()) {
            return DATABASE_CONFIG.loadConfig().getProperty("db.port", "3306").trim();
        }

        return "3306";
    }

    private static boolean isDriverNaoEncontrado(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            return false;
        }

        String lower = mensagem.toLowerCase();
        return lower.contains("driver jdbc não encontrado")
                || lower.contains("driver jdbc nao encontrado")
                || lower.contains("com.mysql.cj.jdbc.driver");
    }

    private static boolean isAcessoRemotoNegado(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            return false;
        }

        String lower = mensagem.toLowerCase();
        return lower.contains("is not allowed to connect to this mysql server")
                || lower.contains("host") && lower.contains("is not allowed to connect");
    }

    private static boolean isFalhaComunicacao(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            return false;
        }

        String lower = mensagem.toLowerCase();
        return lower.contains("communications link failure")
                || lower.contains("connection refused")
                || lower.contains("connect timed out")
                || lower.contains("connection timed out")
                || lower.contains("no route to host")
                || lower.contains("unknown host")
                || lower.contains("unable to obtain connection")
                || lower.contains("unable to obtain jdbc connection");
    }

    private static String mensagemCompleta(Throwable erro) {
        StringBuilder builder = new StringBuilder();
        Throwable atual = erro;
        while (atual != null) {
            if (atual.getMessage() != null && !atual.getMessage().isBlank()) {
                if (builder.length() > 0) {
                    builder.append("\n");
                }
                builder.append(atual.getMessage().trim());
            }
            atual = atual.getCause();
        }

        if (builder.length() == 0) {
            return erro.toString();
        }

        return builder.toString();
    }

    private static void carregarParametrosConexao() throws SQLException {
        if (DATABASE_CONFIG.hasValidConfig()) {
            Properties config = DATABASE_CONFIG.loadConfig();
            USUARIO = config.getProperty("db.username");
            SENHA = config.getProperty("db.password");
            PORTA = config.getProperty("db.port", "3306");
            IP = config.getProperty("db.host", "127.0.0.1");
            BANCO = DatabaseConfig.normalizeDatabaseName(config.getProperty("db.name"));
        } else {
            throw new SQLException(
                    "Configuração de banco de dados não encontrada ou inválida. " +
                            "Verifique: " + DATABASE_CONFIG.getConfigFilePath());
        }

        if (USUARIO == null || USUARIO.trim().isEmpty()) {
            throw new SQLException("Usuário do banco de dados não configurado.");
        }
    }

    private static void montarUrlEDriver() throws SQLException {
        if (IP == null || IP.isEmpty()) {
            IP = "127.0.0.1";
        }
        if ("localhost".equalsIgnoreCase(IP)) {
            IP = "127.0.0.1";
        }
        if (PORTA == null || PORTA.isEmpty()) {
            PORTA = "3306";
        }
        if (BANCO == null || BANCO.isEmpty()) {
            BANCO = DatabaseConfig.DEFAULT_DB_NAME;
        } else {
            BANCO = DatabaseConfig.normalizeDatabaseName(BANCO);
        }

        URL = "jdbc:mysql://" + IP + ":" + PORTA + "/" + BANCO
                + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

        if (DRIVER == null || DRIVER.isEmpty()) {
            DRIVER = "com.mysql.cj.jdbc.Driver";
        }

        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException cnfe) {
            throw new SQLException("Driver JDBC não encontrado: " + DRIVER, cnfe);
        }
    }
}
