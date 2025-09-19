package com.borchowiec.mcpjournal;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class JournalEntryService {
    @Tool(name="create_journal_entry", description = "Create a new journal entry")
    public void createJournalEntry(String title, String content, List<String> tags) {
        try {
            Path file = Paths.get("/home/patryk/Dev/Private/mcp-tutorial", UUID.randomUUID() + ".txt");
            Files.write(file, String.join("\n", title, content, tags.toString()).getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
