## ADDED Requirements

### Requirement: App configuration and workflow actions
The client MUST request get_app_config_preview from its existing public method and preserve the existing credential path for workflow operations.

#### Scenario: Get published configuration
- **WHEN** a caller invokes getApp
- **THEN** the URL ends in /api/proxy/api/v1/get_app_config_preview.

### Requirement: Optional results and attachments
The SDK MUST accept legacy responses without extended query, tool, conversation or workflow fields and support referencing an uploaded file in chat.

#### Scenario: File attachment
- **WHEN** a client uploads a file using UploadFile
- **THEN** the multipart request carries the workspace header and the result exposes the FileID.

#### Scenario: No version or binding override
- **WHEN** the caller omits the optional agent version or channel VaultID setting
- **THEN** the request must not request an override.

#### Scenario: Channel credential reference
- **WHEN** a caller explicitly supplies a blank VaultID or combines VaultID with inline credentials
- **THEN** the client rejects the invalid channel configuration before sending it.
