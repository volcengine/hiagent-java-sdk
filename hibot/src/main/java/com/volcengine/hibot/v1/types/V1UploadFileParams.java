package com.volcengine.hibot.v1.types;

public final class V1UploadFileParams {
    public String filename;
    public String contentType;

    public V1UploadFileParams() {}

    public V1UploadFileParams(String filename, String contentType) {
        this.filename = filename;
        this.contentType = contentType;
    }
}
