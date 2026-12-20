package com.volcengine.hibot.v1;

import com.fasterxml.jackson.core.type.TypeReference;
import com.volcengine.hibot.HibotConfig;
import com.volcengine.hibot.internal.RequestExecutor;
import com.volcengine.hibot.internal.Versions;
import com.volcengine.hibot.v1.types.V1UploadBlob;
import com.volcengine.hibot.v1.types.V1UploadBlobParams;
import com.volcengine.hibot.v1.types.V1UploadFile;
import com.volcengine.hibot.v1.types.V1UploadFileParams;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.Buffer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Mirrors go/hibot/v1/uploads.go. */
public final class UploadsService {
    private final RequestExecutor requester;
    private final HibotConfig config;

    public UploadsService(RequestExecutor requester, HibotConfig config) {
        this.requester = requester;
        this.config = config;
    }

    /** Upload a chat attachment. Use the returned fileId in V1MessageFile. */
    public V1UploadFile uploadFile(V1UploadFileParams params, byte[] body) {
        String name = params == null || params.filename == null ? "" : params.filename.trim();
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        if (name.isEmpty()) throw new IllegalArgumentException("hibot: upload filename is required");
        if (body == null) throw new IllegalArgumentException("hibot: upload body is required");

        MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", name, RequestBody.create(body, MediaType.parse("application/octet-stream")));
        if (params.contentType != null && !params.contentType.trim().isEmpty()) {
            builder.addFormDataPart("contentType", params.contentType.trim());
        }
        MultipartBody form = builder.build();
        Buffer buffer = new Buffer();
        try {
            form.writeTo(buffer);
        } catch (IOException e) {
            throw new UncheckedIOException("hibot: encode multipart upload", e);
        }
        RequestExecutor.Action action = new RequestExecutor.Action(config.serverService(), Versions.SERVER, "UploadFile", null);
        action.path = "/v1/files/upload";
        action.workspaceHeader = true;
        V1UploadFile result = requester.doRawAction(action, buffer.readByteArray(), form.contentType().toString(),
                null, new TypeReference<V1UploadFile>() {});
        if (result == null || result.fileId == null || result.fileId.isEmpty()) {
            throw new IllegalStateException("hibot: upload file response missing FileID");
        }
        return result;
    }

    public V1UploadBlob uploadBlob(V1UploadBlobParams params, byte[] body) {
        if (params == null || params.filename == null || params.filename.isEmpty()) {
            throw new IllegalArgumentException("hibot: upload filename is required");
        }
        Map<String, String> query = new LinkedHashMap<>();
        query.put("Filename", params.filename);
        V1UploadBlob result = requester.doRawAction(
                new RequestExecutor.Action(config.upService(), Versions.UP, "UploadBlob", null),
                body == null ? new byte[0] : body,
                params.contentType,
                query,
                new TypeReference<V1UploadBlob>() {});
        if (result == null || result.blobId == null || result.blobId.isEmpty()) {
            throw new IllegalStateException("hibot: upload blob response missing BlobID");
        }
        return result;
    }
}
