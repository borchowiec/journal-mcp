package com.borchowiec.mcpjournal;

import java.util.List;

public record NewJournalEntry(String title, String content, List<String> tags) { }
