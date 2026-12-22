## Context

`chatStreaming`, `chatAgain` and `chatContinue` share one parser. Each valid business payload is a JSON object. The server may add fields or event types independently of SDK releases.

## Goals / Non-Goals

Keep the existing typed API, return usable events and retain the incoming payload. Do not change SSE framing, blocking parsing or Maven publication.

## Decisions

- Preserve the original payload string in a transient field exposed by a read-only accessor. Do not add it to Gson serialization or SDK logging.
- Map `stream_id`, `status` and `total_tokens` as optional values. Keep explicit zero usage.
- Keep existing enum names and typed model classes, and use the base class for unknown event types. Reject invalid JSON instead of silently skipping it.
