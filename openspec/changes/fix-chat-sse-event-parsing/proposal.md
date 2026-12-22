## Why

Java chat streaming can yield `null` for two recognized memory events and discards useful fields from valid events.

## What Changes

- Decode both memory events into their existing model classes.
- Preserve raw chat event JSON and expose observed stream, status and usage fields.
- Preserve existing routes, return types, transport and blocking behavior.

## Capabilities

### New Capabilities

- `chat-sse-parsing`: Decode chat event data while preserving payload compatibility.

### Modified Capabilities

None.

## Impact

`hiagent-api` chat parser and event models. No change to the shared SSE transport, workflows, TOP or Hibot.
