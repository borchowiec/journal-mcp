package com.borchowiec.mcpjournal;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Configuration
public class DbConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(DbConfig.class);

    private final String dbUrl;

    public DbConfig(@Value("${datasource.url}") String dbUrl) {
        this.dbUrl = dbUrl;
    }


    private static final String CREATE_JOURNAL_ENTRY_TABLE = """
            CREATE TABLE IF NOT EXISTS journal_entry (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

    private static final String CREATE_JOURNAL_TAG_TABLE = """
            CREATE TABLE IF NOT EXISTS journal_tag (
                entry_id INTEGER NOT NULL,
                tag TEXT NOT NULL,
                FOREIGN KEY(entry_id) REFERENCES journal_entry(id)
            );
            """;

    @PostConstruct
    public void initDb() {
        LOGGER.info("Connecting to database...");
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            LOGGER.info("Creating schema");
            stmt.executeUpdate(CREATE_JOURNAL_ENTRY_TABLE);
            stmt.executeUpdate(CREATE_JOURNAL_TAG_TABLE);
            LOGGER.info("Schema created");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
