package com.volcengine.hibot.v1.types;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class V1UploadFile {
    @JsonProperty("FileID") public String fileId;
    @JsonProperty("Name") public String name;
    @JsonProperty("ContentType") public String contentType;
    @JsonProperty("SizeBytes") public Long sizeBytes;
}
