# tp2intervals MCP Server

MCP (Model Context Protocol) server that exposes your TrainingPeaks planned workouts to Claude AI (via Cursor or Claude Desktop).

## Prerequisites

1. **tp2intervals** must be running (e.g. `./gradlew bootRun` in `boot/` or `java -jar tp2intervals.jar`)
2. **TrainingPeaks** must be configured in tp2intervals (auth cookie)

## Installation

```bash
cd mcp-server
npm install
npm run build
```

## Cursor Configuration

Add the MCP server to Cursor:

1. Open **Cursor Settings** → **Cursor** → **Tools & MCP**
2. Click **Add new MCP server**
3. Add this configuration (adjust the path if needed):

```json
{
  "mcpServers": {
    "tp2intervals": {
      "command": "node",
      "args": ["/Users/navratil/play/tp2intervals/mcp-server/dist/index.js"],
      "env": {
        "TP2INTERVALS_URL": "http://localhost:8080"
      }
    }
  }
}
```

Or edit `~/.cursor/mcp.json` directly (macOS). Use your actual project path instead of `/Users/navratil/play/tp2intervals/`.

**Project-local config:** Create `.cursor/mcp.json` in the tp2intervals repo root:

```json
{
  "mcpServers": {
    "tp2intervals": {
      "command": "node",
      "args": ["./mcp-server/dist/index.js"],
      "env": {
        "TP2INTERVALS_URL": "http://localhost:8080"
      }
    }
  }
}
```

Then restart Cursor.

## Claude Desktop Configuration

Edit `~/Library/Application Support/Claude/claude_desktop_config.json` (macOS):

```json
{
  "mcpServers": {
    "tp2intervals": {
      "command": "/Users/navratil/play/tp2intervals/mcp-server/run.sh",
      "args": [],
      "env": {
        "TP2INTERVALS_URL": "http://localhost:8080"
      }
    }
  }
}
```

**Important:** Use the full path to `run.sh` (adjust for your system). The wrapper ensures Node 18+ is used—Claude Desktop may otherwise pick up an older Node (e.g. v0.12) that doesn't support ES modules.

If you prefer to use `node` directly, ensure your default Node is 18+:
```bash
nvm alias default 18   # or: nvm use 18
```
Then use `"command": "node"` and `"args": ["/path/to/mcp-server/dist/index.js"]`.

## Environment Variables

| Variable | Default | Description |
|---------|---------|-------------|
| `TP2INTERVALS_URL` | `http://localhost:8080` | Base URL of the tp2intervals app |

## Tools

### get_planned_workouts

Fetches planned workouts for a date range from TrainingPeaks (or TrainerRoad).

**Parameters:**
- `startDate` (required): Start of range, YYYY-MM-DD
- `endDate` (required): End of range, YYYY-MM-DD
- `platform` (optional): `TRAINING_PEAKS` or `TRAINER_ROAD`, default `TRAINING_PEAKS`

**Returns:** JSON array of workouts with names, descriptions, structure, and completed-workout metadata (attachments, comments, compliance) when available.

## Development

```bash
npm run dev   # Run with tsx (no build step)
npm run build # Compile TypeScript
npm start     # Run compiled output
```
