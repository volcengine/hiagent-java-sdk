// Copyright (c) 2024 Bytedance Ltd. and/or its affiliates
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.volcengine.hiagent.api.model.base;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

public class ChatEvent {
    private static final Gson GSON = new Gson();

    private transient String rawJson;

    @SerializedName("stream_id")
    private String streamId;

    @SerializedName("status")
    private String status;

    @SerializedName("event")
    private String event;

    @SerializedName("task_id")
    private String taskId;

    @SerializedName("id")
    private String id;

    @SerializedName("conversation_id")
    private String conversationId;

    @SerializedName("created_at")
    private Integer createdAt;

    public static ChatEvent fromPayload(JsonObject payload, String rawJson, Class<? extends ChatEvent> eventClass) {
        ChatEvent event = GSON.fromJson(payload, eventClass);
        event.rawJson = rawJson;
        return event;
    }

    /**
     * 返回收到的事件 JSON，不含 SSE 前缀。手动创建的事件返回 null。
     */
    public String getRawJson() {
        return rawJson;
    }

    public String getStreamId() {
        return streamId;
    }

    public String getStatus() {
        return status;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Integer getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Integer createdAt) {
        this.createdAt = createdAt;
    }
}
