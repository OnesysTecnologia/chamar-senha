package br.com.onesys.chamarsenha.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

/**
 * Lê as credenciais de conexão compartilhadas pelo Onmex em {@code ~/.onmex/database.properties}.
 */
public class DatabaseConfig {

    public static final String DEFAULT_DB_NAME = "onmex";
    private static final String LEGACY_DB_NAME = "connexone";

    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".onmex";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "database.properties";
    private static final String KEYSTORE_FILE = CONFIG_DIR + File.separator + "onmex.jks";
    private static final String KEYSTORE_PASSWORD = "0nm3x#2025!Sec";
    private static final String LEGACY_KEYSTORE_PASSWORD = "C0nn3x0n3#2025!Sec";
    private static final String KEY_ALIAS = "dbPasswordKey";

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    private SecretKey secretKey;

    public DatabaseConfig() {
        try {
            loadKeyStore();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar keystore do Onmex", e);
        }
    }

    public static String normalizeDatabaseName(String dbName) {
        if (dbName == null || dbName.isBlank()) {
            return DEFAULT_DB_NAME;
        }

        String trimmed = dbName.trim();
        if (LEGACY_DB_NAME.equalsIgnoreCase(trimmed)) {
            return DEFAULT_DB_NAME;
        }

        return trimmed;
    }

    public static String formatarNumeroCaixa(String caixa) {
        if (caixa == null || caixa.trim().isEmpty()) {
            return "001";
        }

        String digits = caixa.trim().replaceAll("\\D", "");
        if (digits.isEmpty()) {
            return "001";
        }

        try {
            int numero = Integer.parseInt(digits);
            if (numero < 0) {
                return "001";
            }
            numero = Math.min(numero, 999);
            return String.format("%03d", numero);
        } catch (NumberFormatException ex) {
            return "001";
        }
    }

    public Properties loadConfig() {
        Properties props = new Properties();
        File configFile = new File(CONFIG_FILE);

        if (!configFile.exists()) {
            return props;
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);

            String encryptedPassword = props.getProperty("db.password");
            if (encryptedPassword != null && !encryptedPassword.isEmpty()) {
                String decryptedPassword = decryptPassword(encryptedPassword);
                if (decryptedPassword != null && !decryptedPassword.isEmpty()) {
                    props.setProperty("db.password", decryptedPassword);
                } else {
                    props.setProperty("db.password", "");
                }
            }

            props.setProperty("db.name", normalizeDatabaseName(props.getProperty("db.name")));
        } catch (IOException e) {
            e.printStackTrace();
        }

        props.setProperty("db.caixa", formatarNumeroCaixa(props.getProperty("db.caixa")));
        return props;
    }

    public String getConfigFilePath() {
        return CONFIG_FILE;
    }

    public boolean hasConfig() {
        return new File(CONFIG_FILE).exists();
    }

    public boolean hasValidConfig() {
        if (!hasConfig()) {
            return false;
        }

        Properties props = loadConfig();
        return isConfigCompleta(props);
    }

    public Properties loadConfigParaEdicao() {
        Properties props = loadConfig();
        if (props.getProperty("db.host", "").isBlank()) {
            props.setProperty("db.host", "127.0.0.1");
        }
        if (props.getProperty("db.port", "").isBlank()) {
            props.setProperty("db.port", "3306");
        }
        if (props.getProperty("db.name", "").isBlank()) {
            props.setProperty("db.name", DEFAULT_DB_NAME);
        }
        props.setProperty("db.caixa", formatarNumeroCaixa(props.getProperty("db.caixa")));
        return props;
    }

    public void salvarConfig(String host, String port, String username, String password, String dbName, String caixa)
            throws IOException {
        Properties props = new Properties();
        props.setProperty("db.host", host == null || host.isBlank() ? "127.0.0.1" : host.trim());
        props.setProperty("db.port", port == null || port.isBlank() ? "3306" : port.trim());
        props.setProperty("db.username", username == null ? "" : username.trim());
        props.setProperty("db.name", normalizeDatabaseName(dbName));
        props.setProperty("db.caixa", formatarNumeroCaixa(caixa));
        props.setProperty("db.password", encryptPassword(password == null ? "" : password));
        gravarArquivo(props);
    }

    private boolean isConfigCompleta(Properties props) {
        String username = props.getProperty("db.username", "");
        String dbName = props.getProperty("db.name", "");
        String password = props.getProperty("db.password", "");

        return username != null && !username.trim().isEmpty()
                && dbName != null && !dbName.trim().isEmpty()
                && password != null && !password.trim().isEmpty();
    }

    private void gravarArquivo(Properties props) throws IOException {
        File configDir = new File(CONFIG_DIR);
        if (!configDir.exists() && !configDir.mkdirs()) {
            throw new IOException("Não foi possível criar o diretório: " + CONFIG_DIR);
        }

        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Onmex Database Configuration");
        }
    }

    private void loadKeyStore() throws Exception {
        File keystoreFile = new File(KEYSTORE_FILE);
        if (!keystoreFile.isFile()) {
            return;
        }

        KeyStore keyStore = KeyStore.getInstance("JCEKS");
        char[] keystorePassword = resolveKeystorePassword(keystoreFile);

        try (FileInputStream fis = new FileInputStream(keystoreFile)) {
            keyStore.load(fis, keystorePassword);
        }

        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) keyStore.getEntry(
                    KEY_ALIAS,
                    new KeyStore.PasswordProtection(keystorePassword)
            );
            secretKey = entry.getSecretKey();
        }
    }

    private char[] resolveKeystorePassword(File keystoreFile) {
        try {
            KeyStore probe = KeyStore.getInstance("JCEKS");
            try (FileInputStream fis = new FileInputStream(keystoreFile)) {
                probe.load(fis, KEYSTORE_PASSWORD.toCharArray());
            }
            return KEYSTORE_PASSWORD.toCharArray();
        } catch (Exception e) {
            return LEGACY_KEYSTORE_PASSWORD.toCharArray();
        }
    }

    private String decrypt(String encryptedText) throws Exception {
        byte[] data = Base64.getDecoder().decode(encryptedText);

        byte[] iv = new byte[IV_LENGTH];
        byte[] encryptedBytes = new byte[data.length - IV_LENGTH];

        System.arraycopy(data, 0, iv, 0, iv.length);
        System.arraycopy(data, iv.length, encryptedBytes, 0, encryptedBytes.length);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] decrypted = cipher.doFinal(encryptedBytes);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private String decryptPassword(String encryptedPassword) {
        if (encryptedPassword == null || encryptedPassword.isEmpty() || secretKey == null) {
            return encryptedPassword;
        }

        try {
            return decrypt(encryptedPassword);
        } catch (Exception e) {
            System.err.println("Erro ao descriptografar senha: " + e.getMessage());
            return null;
        }
    }

    private String encryptPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty() || secretKey == null) {
            return plainPassword == null ? "" : plainPassword;
        }

        try {
            return encrypt(plainPassword);
        } catch (Exception e) {
            System.err.println("Erro ao criptografar senha: " + e.getMessage());
            return plainPassword;
        }
    }

    private String encrypt(String plainText) throws Exception {
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[IV_LENGTH + encryptedBytes.length];
        System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
        System.arraycopy(encryptedBytes, 0, combined, IV_LENGTH, encryptedBytes.length);
        return Base64.getEncoder().encodeToString(combined);
    }
}
