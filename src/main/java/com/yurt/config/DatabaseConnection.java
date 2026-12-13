package com.yurt.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton Tasarım Deseni:
 * İlişkisel veritabanı bağlantısını (SQLite JDBC) ve şema kurulumunu
 * uygulama genelinde tek bir örnek üzerinden thread-safe biçimde yönetir.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_DB_PATH = "data/yurt_yonetim.db";
    private static final String SCHEMA_RESOURCE = "/db/schema.sql";
    private static final String SEED_RESOURCE = "/db/seed.sql";
    private static final String SCHEMA_FALLBACK_PATH = "src/main/resources/db/schema.sql";
    private static final String SEED_FALLBACK_PATH = "src/main/resources/db/seed.sql";

    private static volatile DatabaseConnection instance;

    private final String dbPath;
    private Connection connection;

    private DatabaseConnection() {
        this.dbPath = System.getProperty("yurt.db.path", DEFAULT_DB_PATH);
    }

    /**
     * Thread-safe (double-checked locking) Singleton erişim noktası.
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public String getDbPath() {
        return dbPath;
    }

    /**
     * Aktif SQLite bağlantısını döndürür; bağlantı yoksa veya kapandıysa yeniden açar.
     * Her yeni bağlantıda FOREIGN KEY kısıtlarını etkinleştirir.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            ensureParentDirectoryExists();
            String url = "jdbc:sqlite:" + dbPath;
            connection = DriverManager.getConnection(url);
            try (Statement pragma = connection.createStatement()) {
                pragma.execute("PRAGMA foreign_keys = ON;");
                pragma.execute("PRAGMA busy_timeout = 5000;");
            }
        }
        return connection;
    }

    /**
     * schema.sql dosyasını çalıştırarak tüm tabloları oluşturur.
     * seedDemoData=true ise ve users tablosu boşsa seed.sql demo verilerini yükler.
     */
    public synchronized void initializeDatabase(boolean seedDemoData) throws SQLException, IOException {
        Connection conn = getConnection();
        String schemaSql = loadSqlScript(SCHEMA_RESOURCE, SCHEMA_FALLBACK_PATH);
        executeSqlScript(conn, schemaSql);

        if (seedDemoData && isUsersTableEmpty(conn)) {
            String seedSql = loadSqlScript(SEED_RESOURCE, SEED_FALLBACK_PATH);
            executeSqlScript(conn, seedSql);
        }
    }

    /**
     * Uygulama kapanırken açık veritabanı bağlantısını güvenle kapatır.
     */
    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Veritabanı bağlantısı kapatılırken hata oluştu: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    private void ensureParentDirectoryExists() throws SQLException {
        Path path = Paths.get(dbPath).toAbsolutePath();
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException("Veritabanı klasörü oluşturulamadı: " + parent, e);
            }
        }
    }

    private boolean isUsersTableEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private String loadSqlScript(String classpathResource, String fallbackPath) throws IOException {
        try (InputStream is = DatabaseConnection.class.getResourceAsStream(classpathResource)) {
            if (is != null) {
                return readAllLines(is);
            }
        }
        Path path = Paths.get(fallbackPath);
        if (Files.exists(path)) {
            return Files.readString(path, StandardCharsets.UTF_8);
        }
        throw new IOException("SQL script dosyası bulunamadı: " + classpathResource + " veya " + fallbackPath);
    }

    private String readAllLines(InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * SQL script'ini yorum satırlarından temizleyip tekil ifadeler halinde transaction içinde çalıştırır.
     */
    private void executeSqlScript(Connection conn, String scriptContent) throws SQLException {
        List<String> statements = splitSqlStatements(scriptContent);
        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (Statement stmt = conn.createStatement()) {
            for (String sql : statements) {
                stmt.execute(sql);
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }

    /**
     * Tek tırnaklı string sabitlerini koruyarak '--' yorumlarını temizler ve ';' ile böler.
     */
    static List<String> splitSqlStatements(String scriptContent) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        int len = scriptContent.length();

        for (int i = 0; i < len; i++) {
            char c = scriptContent.charAt(i);
            char next = (i + 1 < len) ? scriptContent.charAt(i + 1) : '\0';

            if (!inSingleQuote && c == '-' && next == '-') {
                // Satır sonuna kadar yorum satırını atla
                while (i < len && scriptContent.charAt(i) != '\n') {
                    i++;
                }
                current.append('\n');
                continue;
            }

            if (c == '\'') {
                if (inSingleQuote && next == '\'') {
                    // Kaçışlı tek tırnak ('')
                    current.append("''");
                    i++;
                    continue;
                }
                inSingleQuote = !inSingleQuote;
            }

            if (!inSingleQuote && c == ';') {
                String trimmed = current.toString().trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        String trailing = current.toString().trim();
        if (!trailing.isEmpty()) {
            result.add(trailing);
        }
        return result;
    }
}
