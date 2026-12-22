## ADDED Requirements

### Requirement: Chat event payload compatibility

The Java SDK SHALL return a non-null event for valid chat event objects and retain the original business JSON.

#### Scenario: Long-term memory event

- **WHEN** a long-term memory start or end event arrives
- **THEN** the SDK returns the corresponding existing typed event

#### Scenario: Future event type

- **WHEN** an unrecognized event arrives between recognized events
- **THEN** the SDK returns a base event with the original JSON and allows the caller to continue consuming the stream

#### Scenario: Stream metadata and usage

- **WHEN** the server sends `stream_id`, `status` or `total_tokens` on their supported event types
- **THEN** the SDK exposes the value and distinguishes missing usage from zero

#### Scenario: Stream termination

- **WHEN** the stream closes or sends `[DONE]`
- **THEN** the iterator ends without yielding a `ChatEvent` for the transport marker
