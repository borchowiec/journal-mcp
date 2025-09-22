package com.borchowiec.mcpjournal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JournalEntryRepository {
    private final String dbUrl;

    public JournalEntryRepository(@Value("${datasource.url}") String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void save(NewJournalEntry journalEntry) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            conn.setAutoCommit(false);

            String insertEntry = "INSERT INTO journal_entry (title, content) VALUES (?, ?)";
            String insertTag = "INSERT INTO journal_tag (entry_id, tag) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertEntry, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, journalEntry.title());
                ps.setString(2, journalEntry.content());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    long entryId = rs.getLong(1);

                    try (PreparedStatement pts = conn.prepareStatement(insertTag)) {
                        for (String tag : journalEntry.tags()) {
                            pts.setLong(1, entryId);
                            pts.setString(2, tag);
                            pts.addBatch();
                        }
                        pts.executeBatch();
                    }
                }
            }
            conn.commit();
        }
    }

    public List<JournalEntry> getLastEntries(int numberOfEntries) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            String selectEntry = "SELECT * FROM journal_entry ORDER BY created_at DESC LIMIT ?";
            try (PreparedStatement ps = conn.prepareStatement(selectEntry)) {
                ps.setInt(1, numberOfEntries);
                List<JournalEntry> entries = new ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long id = rs.getLong("id");
                        String title = rs.getString("title");
                        String content = rs.getString("content");
                        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

                        String selectTag = "SELECT tag FROM journal_tag WHERE entry_id = ?";
                        try (PreparedStatement pts = conn.prepareStatement(selectTag)) {
                            pts.setLong(1, id);
                            List<String> tags = new ArrayList<>();
                            try (ResultSet trs = pts.executeQuery()) {
                                while (trs.next()) {
                                    tags.add(trs.getString("tag"));
                                }
                            }
                            entries.add(new JournalEntry(id, title, content, createdAt, tags));
                        }
                    }
                }
                return entries;
            }
        }
    }

    public List<JournalEntry> getEntriesBetweenDates(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            String selectEntry = "SELECT * FROM journal_entry WHERE created_at >= ? AND created_at <= ?";
            try (PreparedStatement ps = conn.prepareStatement(selectEntry)) {
                ps.setObject(1, startDate);
                ps.setObject(2, endDate);
                List<JournalEntry> entries = new ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long id = rs.getLong("id");
                        String title = rs.getString("title");
                        String content = rs.getString("content");
                        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

                        String selectTag = "SELECT tag FROM journal_tag WHERE entry_id = ?";
                        try (PreparedStatement pts = conn.prepareStatement(selectTag)) {
                            pts.setLong(1, id);
                            List<String> tags = new ArrayList<>();
                            try (ResultSet trs = pts.executeQuery()) {
                                while (trs.next()) {
                                    tags.add(trs.getString("tag"));
                                }
                            }
                            entries.add(new JournalEntry(id, title, content, createdAt, tags));
                        }
                    }
                }
                return entries;
            }
        }
    }
}
