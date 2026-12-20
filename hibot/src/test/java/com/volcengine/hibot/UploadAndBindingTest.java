package com.volcengine.hibot;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.Headers;
import com.volcengine.hibot.testutil.MockHibotServer;
import com.volcengine.hibot.v1.types.*;
import okio.ByteString;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class UploadAndBindingTest {
    private MockHibotServer server;
    private Hibot client;

    @BeforeEach void setUp() throws IOException {
        server = new MockHibotServer();
        client = new Hibot(HibotConfig.builder().endpoint(server.baseUrl() + "/proxy/")
                .serverService("custom-server").workspaceId("ws").productCode("product")
                .accessKey("test").secretKey("test").build());
    }

    @AfterEach void tearDown() {
        client.close();
        server.close();
    }

    @Test void uploadsBinaryFileThenUsesReturnedIdInChat() {
        AtomicReference<Headers> uploadHeaders = new AtomicReference<>();
        server.onRequest((req, ex) -> {
            try {
                if (req.action().equals("UploadFile")) {
                    uploadHeaders.set(ex.getRequestHeaders());
                    MockHibotServer.writeJson(ex, 200, "{\"Result\":{\"FileID\":\"from-upload\","
                            + "\"SizeBytes\":3,\"Name\":\"a.pdf\",\"ContentType\":\"application/pdf\"}}");
                } else {
                    MockHibotServer.writeOk(ex, Collections.singletonMap("Message", "ok"));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        byte[] data = {(byte) 0xff, 0, 42};
        for (String mime : new String[]{null, "application/pdf"}) {
            V1UploadFile file = client.v1.uploads.uploadFile(new V1UploadFileParams("dir/a.pdf", mime), data);
            MockHibotServer.RecordedRequest upload = server.last();
            assertEquals("/proxy/v1/files/upload", upload.path);
            assertEquals("UploadFile", upload.action());
            assertEquals("2026-04-23", upload.version());
            assertEquals("custom-server", upload.topService);
            assertTrue(upload.authorization.contains("/custom-server/request"));
            assertTrue(upload.contentType.startsWith("multipart/form-data; boundary="));
            String form = new String(upload.body, StandardCharsets.ISO_8859_1);
            assertTrue(form.contains("name=\"file\"; filename=\"a.pdf\""));
            assertTrue(form.contains("\r\n\r\n\u00ff\u0000*\r\n"));
            assertEquals(mime != null, form.contains("name=\"contentType\""));
            if (mime != null) assertTrue(form.contains("\r\n\r\napplication/pdf\r\n"));
            assertEquals("ws", uploadHeaders.get().getFirst("X-Top-Workspace-Id"));
            assertEquals("product", uploadHeaders.get().getFirst("X-Trace-Product-Code"));
            assertEquals(ByteString.of(upload.body).sha256().hex(), uploadHeaders.get().getFirst("X-Content-Sha256"));
            assertEquals(Long.valueOf(3), file.sizeBytes);
            assertEquals("a.pdf", file.name);
            assertEquals("application/pdf", file.contentType);

            V1MessageFile attachment = new V1MessageFile();
            attachment.fileId = file.fileId;
            V1SessionChatParams chat = new V1SessionChatParams();
            chat.agentId = "agent";
            chat.files = Collections.singletonList(attachment);
            client.v1.sessions.chat("session", chat);
            assertEquals("from-upload", server.last().bodyJson().at("/Files/0/FileID").asText());
        }
    }

    @Test void invalidUploads() {
        V1UploadFileParams params = new V1UploadFileParams("empty", null);
        assertThrows(IllegalArgumentException.class, () -> client.v1.uploads.uploadFile(params, null));
        assertThrows(IllegalArgumentException.class, () -> client.v1.uploads.uploadFile(
                new V1UploadFileParams("  ", null), new byte[0]));
        assertTrue(server.recorded().isEmpty());
        assertThrows(IllegalStateException.class, () -> client.v1.uploads.uploadFile(params, new byte[0]));
        server.onRequest((req, ex) -> {
            try {
                MockHibotServer.writeJson(ex, 400, "{\"ResponseMetadata\":{\"Error\":{\"Code\":\"InvalidFile\"}}}");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        assertEquals("InvalidFile", assertThrows(ApiException.class,
                () -> client.v1.uploads.uploadFile(params, new byte[0])).code());
    }

    @Test void channelConfigVaultIsNestedAndNullable() {
        V1CreateChannelActionRequest create = new V1CreateChannelActionRequest();
        create.payload = new V1CreateChannelRequest();
        create.payload.feishuConfig = new V1FeishuChannelConfig();
        create.payload.feishuConfig.vaultId = "vault";
        client.v1.channels.create(create);
        assertEquals("vault", server.last().bodyJson().at("/Payload/FeishuConfig/VaultID").asText());
        create.payload.feishuConfig.appId = "cli_example";
        assertThrows(IllegalArgumentException.class, () -> client.v1.channels.create(create));
        V1UpdateChannelActionRequest update = new V1UpdateChannelActionRequest();
        update.payload = new V1UpdateChannelRequest();
        update.payload.weComConfig = new V1WeComChannelConfig();
        for (String vault : new String[]{null, "v2"}) {
            update.payload.weComConfig.vaultId = vault;
            client.v1.channels.update(update);
            JsonNode config = server.last().bodyJson().at("/Payload/WeComConfig");
            assertEquals(vault != null, config.has("VaultID"));
            if (vault != null) assertEquals(vault, config.get("VaultID").asText());
        }
        update.payload.weComConfig.secret = "inline-test";
        assertThrows(IllegalArgumentException.class, () -> client.v1.channels.update(update));
        int sent = server.recorded().size();
        create.payload.feishuConfig.appId = null;
        update.payload.weComConfig.secret = null;
        for (String blank : new String[]{"", " \t", "\u3000"}) {
            create.payload.feishuConfig.vaultId = update.payload.weComConfig.vaultId = blank;
            assertThrows(IllegalArgumentException.class, () -> client.v1.channels.create(create));
            assertThrows(IllegalArgumentException.class, () -> client.v1.channels.update(update));
        }
        assertEquals(sent, server.recorded().size());
    }

    @Test void agentCreateAndUpdatePreserveExplicitFalse() {
        server.onRequest((req, ex) -> {
            try {
                MockHibotServer.writeOk(ex, Collections.singletonMap("ID", "agent"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        V1AgentNewParams create = new V1AgentNewParams();
        create.envId = "env";
        V1AgentUpdateParams update = new V1AgentUpdateParams();
        update.agentId = "agent";
        for (Boolean flag : new Boolean[]{null, false, true}) {
            create.skipVersionCreation = update.skipVersionCreation = flag;
            client.v1.agents.create(create);
            assertFlag(server.last().bodyJson(), flag);
            client.v1.agents.update(update);
            assertFlag(server.last().bodyJson(), flag);
        }
    }

    private static void assertFlag(JsonNode body, Boolean expected) {
        assertEquals(expected != null, body.has("SkipVersionCreation"));
        if (expected != null) assertEquals(expected.booleanValue(), body.get("SkipVersionCreation").booleanValue());
    }
}
