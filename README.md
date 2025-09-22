# Mcp Journal

Simple MCP Journal. Adds and retrieves journal entries.

## Tools

- Create Journal Entry
- Get Last Entries
- Get Entries Between Dates

## Claude Desktop Example

- run `mvn clean package`
- find `claude_desktop_config.json` file
- add the mcp server

```json
{
  "mcpServers": {
    "journal": {
      "command": "/path/to/jdk/24.0.2-amzn/bin/java",
      "args": [
        "-jar",
        "/path/to/jar/that/you/packaged/earlier/mcpjournal-0.0.1-SNAPSHOT.jar"
      ],
      "enabled": true,
      "env": {
        "LOGGING_FILE_NAME": "/path/to/logs/main.log",
        "DATASOURCE_URL": "jdbc:sqlite:/path/to/h2/db/journal.db"
      }
    }
  }
}

```