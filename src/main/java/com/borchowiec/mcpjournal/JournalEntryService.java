package com.borchowiec.mcpjournal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class JournalEntryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(JournalEntryService.class);

    private final JournalEntryRepository journalEntryRepository;

    public JournalEntryService(JournalEntryRepository journalEntryRepository) {
        this.journalEntryRepository = journalEntryRepository;
    }

    @Tool(name = "create_journal_entry", description = "Create a new journal entry")
    public void createJournalEntry(String title,
                                   String content,
                                   List<String> tags) throws IOException, SQLException {
        LOGGER.info("Creating journal entry");
        var journalEntry = new NewJournalEntry(title, content, tags);
        journalEntryRepository.save(journalEntry);
        LOGGER.info("Journal entry created");
    }

    @Tool(name = "get_last_entries", description = "Get last n journal entries")
    public List<JournalEntry> getLastEntries(int numberOfEntries) throws SQLException {
        LOGGER.info("Getting last {} entries", numberOfEntries);
        return journalEntryRepository.getLastEntries(numberOfEntries);
    }

    @Tool(name = "get_entries_between_dates", description = "Get journal entries between start and end date")
    public List<JournalEntry> getEntriesBetweenDates(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        LOGGER.info("Getting journal entries between {} and {}", startDate, endDate);
        return journalEntryRepository.getEntriesBetweenDates(startDate, endDate);
    }
}
