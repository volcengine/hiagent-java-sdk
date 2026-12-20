package com.volcengine.hiagent.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.volcengine.hiagent.api.model.*;
import com.volcengine.hiagent.api.model.base.WorkflowEvent;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReference;

import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.junit.jupiter.api.Assertions.*;

class PublicApiAlignmentTest {
    private final Gson gson = new Gson();
    private final AtomicReference<Request> captured = new AtomicReference<>();

    private ChatClient app(String reply) {
        ChatClient client = new ChatClient("https://app.invalid", "app-key");
        client.setHttpClient(new OkHttpClient.Builder().addInterceptor(chain -> {
            captured.set(chain.request());
            return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                    .code(200).message("OK").body(ResponseBody.create(reply,
                            MediaType.parse(chain.request().header("Accept")))).build();
        }).build());
        return client;
    }

    private JsonObject received(String action) throws Exception {
        Request request = captured.get();
        assertEquals("/api/proxy/api/v1/" + action, request.url().encodedPath());
        assertEquals("POST", request.method());
        assertEquals("app-key", request.header("Apikey"));
        Buffer buffer = new Buffer();
        request.body().writeTo(buffer);
        return JsonParser.parseString(buffer.readUtf8()).getAsJsonObject();
    }

    @Test
    void readsPreviewFromRegisteredAppRoute() throws Exception {
        GetAppConfigPreviewRequest req = new GetAppConfigPreviewRequest();
        req.setUserID("u");
        assertEquals("Assistant", app("{\"Name\":\"Assistant\"}").getApp(req).getName());
        assertEquals("u", received("get_app_config_preview").get("UserID").getAsString());
    }

    @Test
    void stopAndResumeSendRunIdentityAndSelectResponseMode() throws Exception {
        StopRunAppWorkflowRequest stop = new StopRunAppWorkflowRequest();
        stop.setUserID("u");
        stop.setRunID("r");
        assertNotNull(app("{}").stopRunAppWorkflow(stop));
        assertEquals(JsonParser.parseString("{\"UserID\":\"u\",\"RunId\":\"r\"}"),
                received("stop_run_app_workflow"));

        SyncResumeAppWorkflowRequest resume = new SyncResumeAppWorkflowRequest();
        resume.setUserID("u");
        resume.setUserType(singletonList("App")); // Existing callers use this setter.
        resume.setRunID("r");
        resume.setInput("{\"query\":\"continue\"}");
        resume.setStream(true);
        assertEquals("done", app("{\"output\":\"done\"}").syncResumeAppWorkflow(resume).getOutput());
        JsonObject body = received("sync_resume_app_workflow");
        assertEquals("App", body.get("UserType").getAsString());
        assertEquals("r", body.get("RunId").getAsString());
        assertEquals("{\"query\":\"continue\"}", body.get("Input").getAsString());
        assertFalse(body.get("IsStream").getAsBoolean());
        assertThrows(IllegalArgumentException.class, () -> resume.setUserType(Arrays.asList("IAM", "App")));

        Iterator<WorkflowEvent> events = app("data: {\"event\":\"flow_end\",\"run_id\":\"r\"}\n\ndata: [DONE]\n\n")
                .syncResumeAppWorkflowStreaming(resume).iterator();
        WorkflowEvent event = events.next();
        assertTrue(event instanceof FlowEndWorkflowEvent);
        assertEquals("r", event.getRunId());
        assertFalse(events.hasNext());
        assertTrue(received("sync_resume_app_workflow").get("IsStream").getAsBoolean());
        assertEquals("text/event-stream", captured.get().header("Accept"));
    }

    @Test
    void querySerializesOnlySelectedRetrievalConditions() {
        QueryRequest req = new QueryRequest();
        req.setDatasetIDs(singletonList("ds"));
        assertEquals("{\"DatasetIds\":[\"ds\"]}", gson.toJson(req));
        req.setDocumentIDs(singletonMap("ds", singletonList("doc")));
        req.setMultimodalQueryURLs(singletonList("https://example.org/photo"));
        req.setReturnVideoFrames(false);
        req.setEnableDocumentAggregateSort(true);
        req.setMetadata(singletonMap("channel", "docs"));
        req.setOriginalKeywords(singletonList("report"));
        QueryRequest.DatasetInfo dataset = new QueryRequest.DatasetInfo();
        dataset.setDatasetID("ds");
        dataset.setExcludeLabels(singletonList("date"));
        req.setDatasetsInfo(singletonList(dataset));
        QueryRequest.UserInfo user = new QueryRequest.UserInfo();
        user.setUserID("reader");
        user.setUserChannel("App");
        req.setUserInfo(user);
        QueryRequest.Weights weights = new QueryRequest.Weights();
        weights.setVectorWeight(0.7);
        weights.setKeywordWeight(0.3);
        req.setRerankWeights(weights);
        assertEquals(JsonParser.parseString("{\"DatasetIds\":[\"ds\"],\"DocumentIDs\":{\"ds\":[\"doc\"]},"
                + "\"MultimodalQueryURLs\":[\"https://example.org/photo\"],\"ReturnVideoFrames\":false,"
                + "\"EnableDocumentAggregateSort\":true,\"Metadata\":{\"channel\":\"docs\"},"
                + "\"OriginalKeywords\":[\"report\"],\"DatasetsInfo\":[{\"DatasetID\":\"ds\",\"ExcludeLabels\":[\"date\"]}],"
                + "\"UserInfo\":{\"UserID\":\"reader\",\"UserChannel\":\"App\"},"
                + "\"RerankWeights\":{\"VectorWeight\":0.7,\"KeywordWeight\":0.3}}"), gson.toJsonTree(req));
    }

    @Test
    void queryReadsTextPdfAndVideoSegments() {
        QueryResponse results = gson.fromJson("{\"Results\":[{\"Content\":\"plain\"},"
                + "{\"OrientationContent\":{\"Content\":{\"Orientations\":[{\"PageNumber\":4,\"Rects\":[1,2,3,4]}]}}},"
                + "{\"VideoAudioInfo\":{\"FrameUrls\":[\"frame.jpg\"]},\"DocumentLabels\":[{\"Name\":\"topic\"}]}],"
                + "\"Metadata\":{\"Keywords\":\"q\"},\"ModelUsageInfo\":{\"embed\":{\"TotalTokens\":5000000000}}}", QueryResponse.class);
        assertEquals("plain", results.getResults().get(0).getContent());
        assertNull(results.getResults().get(0).getVideoAudioInfo());
        assertEquals(4L, results.getResults().get(1).getOrientationContent().getContent().getOrientations().get(0).getPageNumber());
        assertEquals(singletonList("frame.jpg"), results.getResults().get(2).getVideoAudioInfo().getFrameUrls());
        assertEquals("topic", results.getResults().get(2).getDocumentLabels().get(0).getName());
        assertEquals("q", results.getMetadata().getKeywords());
        assertEquals(5000000000L, results.getModelUsageInfo().get("embed").getTotalTokens());
    }

    @Test
    void archivedToolsRetainStructuredAndRawSchemas() {
        GetArchivedToolResponse traditional = gson.fromJson("{\"InputSchema\":{\"Name\":\"input\"},"
                + "\"OutputSchema\":{\"Name\":\"output\"}}", GetArchivedToolResponse.class);
        assertEquals("input", traditional.getInputSchema().getName());
        assertEquals("output", traditional.getOutputSchema().getName());
        assertNull(traditional.getOutputSchemaJSON());
        GetArchivedToolResponse live = gson.fromJson("{\"InputSchemaJSON\":\"{\\\"type\\\":\\\"string\\\"}\","
                + "\"OutputSchemaJSON\":\"{}\"}", GetArchivedToolResponse.class);
        assertEquals("{\"type\":\"string\"}", live.getInputSchemaJSON());
        assertEquals("{}", live.getOutputSchemaJSON());
        assertNull(live.getInputSchema());
    }

    @Test
    void completedWorkflowReturnsFileReceiptOnRunAndPoll() throws Exception {
        ChatClient client = app("{\"result_artifacts\":[{\"name\":\"report.csv\",\"content_type\":\"text/csv\","
                + "\"size_bytes\":5000000000,\"artifact_id\":\"a\",\"version_id\":\"v\","
                + "\"up_workspace_id\":\"ws\",\"namespace\":\"files\"}]}");
        for (SyncRunAppWorkflowResponse result : Arrays.asList(client.syncRunAppWorkflow(new SyncRunAppWorkflowRequest()),
                client.queryRunAppProcess(new QueryRunAppProcessRequest()))) {
            SyncRunAppWorkflowResponse.ResultArtifact file = result.getResultArtifacts().get(0);
            assertEquals("report.csv", file.getName());
            assertEquals("text/csv", file.getContentType());
            assertEquals(5000000000L, file.getSizeBytes());
            assertEquals("a", file.getArtifactID());
            assertEquals("v", file.getVersionID());
            assertEquals("ws", file.getUpWorkspaceID());
            assertEquals("files", file.getNamespace());
        }
        assertNull(app("{\"runId\":\"r\"}").queryRunAppProcess(new QueryRunAppProcessRequest()).getResultArtifacts());
    }

    @Test
    void conversationsDistinguishMissingFieldsAndReadPublicArtifacts() throws Exception {
        GetConversationListResponse list = app("{\"ConversationList\":[{},{\"IsProcessing\":false}]}")
                .getConversationList(new GetConversationListRequest());
        assertNull(list.getConversationList().get(0).getIsProcessing());
        assertEquals(Boolean.FALSE, list.getConversationList().get(1).getIsProcessing());
        String message = "{\"AnswerInfo\":{\"TraceTruncated\":true,\"ArtifactManifest\":{\"Ready\":true,"
                + "\"Items\":[{\"ArtifactID\":\"a\",\"VersionID\":\"v\",\"Name\":\"report\"}]}}}";
        MessageAnswerInfo answer = app("{\"MessageInfo\":" + message + "}")
                .getMessageInfo(new GetMessageInfoRequest()).getMessageInfo().getAnswerInfo();
        assertTrue(answer.getTraceTruncated());
        assertTrue(answer.getArtifactManifest().getReady());
        assertEquals("v", answer.getArtifactManifest().getItems().get(0).getVersionID());
        GetConversationMessageResponse history = app("{\"Messages\":[" + message + ",{\"AnswerInfo\":{}}]}")
                .getConversationMessages(new GetConversationMessageRequest());
        assertEquals("a", history.getMessages().get(0).getAnswerInfo().getArtifactManifest().getItems().get(0).getArtifactID());
        assertNull(history.getMessages().get(1).getAnswerInfo().getArtifactManifest());
        assertNull(history.getMessages().get(1).getAnswerInfo().getTraceTruncated());
    }
}
