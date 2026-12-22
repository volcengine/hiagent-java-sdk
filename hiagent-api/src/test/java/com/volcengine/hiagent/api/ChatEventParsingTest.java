package com.volcengine.hiagent.api;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.volcengine.hiagent.api.model.ChatAgainRequest;
import com.volcengine.hiagent.api.model.ChatContinueRequest;
import com.volcengine.hiagent.api.model.ChatRequest;
import com.volcengine.hiagent.api.model.LongTermMemoryRetrieveChatEvent;
import com.volcengine.hiagent.api.model.LongTermMemoryRetrieveEndChatEvent;
import com.volcengine.hiagent.api.model.MessageChatEvent;
import com.volcengine.hiagent.api.model.MessageCostChatEvent;
import com.volcengine.hiagent.api.model.MessageOutputEndChatEvent;
import com.volcengine.hiagent.api.model.StreamingChatEventType;
import com.volcengine.hiagent.api.model.base.ChatEvent;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

class ChatEventParsingTest {
    private final ChatClient client = new ChatClient("https://app.invalid", "test-key");

    @ParameterizedTest
    @EnumSource(StreamingChatEventType.class)
    void decodesEveryDeclaredEvent(StreamingChatEventType type) {
        String payload = "{\"event\":\"" + type.getValue() + "\"}";
        ChatEvent event = client.parseChatEvent(payload);
        assertNotNull(event);
        assertEquals(type.getValue(), event.getEvent());
        assertEquals(payload, event.getRawJson());
    }

    @Test
    void memoryEventsUseTheirExistingModels() {
        String start = "{\"event\":\"long_term_memory_retrieve\",\"query\":\"hello\"}";
        String end = "{\"event\":\"long_term_memory_retrieve_end\",\"answer\":\"recall\"}";
        assertEquals("hello", ((LongTermMemoryRetrieveChatEvent) client.parseChatEvent(start)).getQuery());
        assertEquals("recall", ((LongTermMemoryRetrieveEndChatEvent) client.parseChatEvent(end)).getAnswer());
    }

    @Test
    void exposesObservedStreamStatusAndUsageFields() {
        String message = "{\"event\":\"message\",\"answer\":\"你\",\"stream_id\":\"m:agent-message\"}";
        MessageChatEvent chunk = (MessageChatEvent) client.parseChatEvent(message);
        assertEquals("你", new Gson().toJsonTree(chunk).getAsJsonObject().get("answer").getAsString());
        assertEquals("m:agent-message", chunk.getStreamId());
        assertEquals(message, chunk.getRawJson());
        assertEquals(JsonParser.parseString(message), new Gson().toJsonTree(chunk));

        String end = "{\"event\":\"message_output_end\",\"stream_id\":\"m:agent-message\",\"status\":\"completed\"}";
        MessageOutputEndChatEvent ended = (MessageOutputEndChatEvent) client.parseChatEvent(end);
        assertEquals("completed", ended.getStatus());
        assertEquals("m:agent-message", ended.getStreamId());
        ChatEvent thoughtEnd = client.parseChatEvent("{\"event\":\"think_message_output_end\",\"status\":\"completed\"}");
        assertEquals("completed", thoughtEnd.getStatus());
        assertNull(thoughtEnd.getStreamId());

        String cost = "{\"event\":\"message_cost\",\"input_tokens\":0,\"output_tokens\":9289,\"total_tokens\":9289}";
        assertEquals(9289, ((MessageCostChatEvent) client.parseChatEvent(cost)).getTotalTokens());
        assertEquals(0, ((MessageCostChatEvent) client.parseChatEvent(
                "{\"event\":\"message_cost\",\"total_tokens\":0}")).getTotalTokens());
        assertNull(((MessageCostChatEvent) client.parseChatEvent("{\"event\":\"message_cost\"}")).getTotalTokens());
        assertNull(new ChatEvent().getRawJson());
    }

    @Test
    void chatStreamingContinuesPastUnknownEventsAndStopsAtDone() throws Exception {
        String queue = "{\"event\":\"queue/started\",\"queueId\":\"q-1\"}";
        mockStream("chat_query_v2", "event:text\ndata:{\"event\":\"message\",\"answer\":\"first\"}\n\n"
                + "data: " + queue + "\n\n"
                + "data:data: {\"event\":\"message\",\"answer\":\"last\"}\n\n"
                + "data:[DONE]\n\n"
                + "data:{\"event\":\"message\",\"answer\":\"ignored\"}\n\n");
        Iterator<ChatEvent> events = client.chatStreaming(new ChatRequest()).iterator();
        assertEquals("first", JsonParser.parseString(events.next().getRawJson()).getAsJsonObject().get("answer").getAsString());
        ChatEvent unknown = events.next();
        assertEquals(ChatEvent.class, unknown.getClass());
        assertEquals("queue/started", unknown.getEvent());
        assertEquals(queue, unknown.getRawJson());
        assertEquals("last", JsonParser.parseString(events.next().getRawJson()).getAsJsonObject().get("answer").getAsString());
        assertFalse(events.hasNext());
    }

    @Test
    void chatAgainAndContinueUseSameParserAndAcceptEof() throws Exception {
        String payload = "{\"event\":\"long_term_memory_retrieve_end\",\"answer\":\"recall\"}";
        mockStream("query_again_v2", "data:" + payload + "\n\n");
        Iterator<ChatEvent> again = client.chatAgain(new ChatAgainRequest()).iterator();
        assertEquals("recall", ((LongTermMemoryRetrieveEndChatEvent) again.next()).getAnswer());
        assertFalse(again.hasNext());

        String end = "{\"event\":\"message_end\"}";
        mockStream("chat_continue", "data:" + end + "\n\n");
        Iterator<ChatEvent> continued = client.chatContinue(new ChatContinueRequest()).iterator();
        assertEquals("message_end", continued.next().getEvent());
        assertFalse(continued.hasNext());
    }

    @Test
    void rejectsMalformedJsonAndNullPayload() {
        assertThrows(JsonParseException.class, () -> client.parseChatEvent("{\"event\":"));
        assertThrows(JsonParseException.class, () -> client.parseChatEvent("null"));
    }

    private void mockStream(String route, String body) {
        client.setHttpClient(new OkHttpClient.Builder().addInterceptor(chain -> {
            assertEquals("/api/proxy/api/v1/" + route, chain.request().url().encodedPath());
            return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                    .code(200).message("OK")
                    .body(ResponseBody.create(body, MediaType.parse("text/event-stream"))).build();
        }).build());
    }
}
