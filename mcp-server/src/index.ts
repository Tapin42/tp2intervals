#!/usr/bin/env node
/**
 * MCP server for tp2intervals - exposes planned workouts from TrainingPeaks to Claude/Cursor.
 *
 * Requires: tp2intervals app running (e.g. http://localhost:8080)
 * Configure in Cursor: Settings > Tools & MCP > Add server
 */

import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { z } from "zod";

const BASE_URL = process.env.TP2INTERVALS_URL || "http://localhost:8080";

const server = new McpServer({
  name: "tp2intervals",
  version: "1.0.0",
});

server.tool(
  "get_planned_workouts",
  "Fetch planned workouts from tp2intervals (TrainingPeaks or TrainerRoad) for a date range. Returns workout names, descriptions, structure, and completed-workout metadata when available.",
  {
    startDate: z.string().describe("Start of date range (YYYY-MM-DD)"),
    endDate: z.string().describe("End of date range (YYYY-MM-DD)"),
    platform: z
      .enum(["TRAINING_PEAKS", "TRAINER_ROAD"])
      .default("TRAINING_PEAKS")
      .describe("Source platform for workouts"),
  },
  async ({ startDate, endDate, platform }) => {
    try {
      const url = `${BASE_URL}/api/planned-workouts?startDate=${encodeURIComponent(startDate)}&endDate=${encodeURIComponent(endDate)}&platform=${platform}`;
      const res = await fetch(url);

      if (!res.ok) {
        const errText = await res.text();
        return {
          content: [
            {
              type: "text" as const,
              text: `Error ${res.status}: ${errText}. Ensure tp2intervals is running at ${BASE_URL} and TrainingPeaks is configured.`,
            },
          ],
          isError: true,
        };
      }

      const workouts = await res.json();
      const text =
        workouts.length === 0
          ? `No planned workouts found for ${startDate} to ${endDate} (${platform}).`
          : JSON.stringify(workouts, null, 2);

      return {
        content: [{ type: "text" as const, text }],
      };
    } catch (err) {
      const message = err instanceof Error ? err.message : String(err);
      return {
        content: [
          {
            type: "text" as const,
            text: `Failed to fetch workouts: ${message}. Is tp2intervals running at ${BASE_URL}?`,
          },
        ],
        isError: true,
      };
    }
  }
);

const transport = new StdioServerTransport();
await server.connect(transport);
