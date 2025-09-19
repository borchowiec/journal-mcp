package com.borchowiec.mcpjournal;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class McpjournalApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpjournalApplication.class, args);
    }

    @Bean
    public List<ToolCallback> tools(JournalEntryService journalEntryService) {
        return List.of(ToolCallbacks.from(journalEntryService));
    }

}
