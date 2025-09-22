package com.borchowiec.mcpjournal;

import java.time.LocalDateTime;
import java.util.List;

public record JournalEntry(Long id, String title, String content, LocalDateTime createdAt, List<String> tags) { }
