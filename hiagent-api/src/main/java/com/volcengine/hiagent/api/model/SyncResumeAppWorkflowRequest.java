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
package com.volcengine.hiagent.api.model;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class SyncResumeAppWorkflowRequest {

    @SerializedName("UserID")
    private String userID;

    @SerializedName("UserType")
    private String userType;

    @SerializedName("RunId")
    private String runID;

    @SerializedName("Input")
    private String input;

    @SerializedName("Debug")
    private Boolean debug;

    @SerializedName("IsStream")
    private Boolean isStream;

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    /** @deprecated Use {@link #getUserTypeValue()} for the scalar wire value. */
    @Deprecated
    public List<String> getUserType() {
        return userType == null ? null : Collections.singletonList(userType);
    }

    /** @deprecated Use {@link #setUserTypeValue(String)}. */
    @Deprecated
    public void setUserType(List<String> userType) {
        if (userType != null && userType.size() > 1) {
            throw new IllegalArgumentException("UserType accepts only one value");
        }
        this.userType = userType == null || userType.isEmpty() ? null : userType.get(0);
    }

    public String getUserTypeValue() {
        return userType;
    }

    public void setUserTypeValue(String userType) {
        this.userType = userType;
    }

    public String getRunID() {
        return runID;
    }

    public void setRunID(String runID) {
        this.runID = runID;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public Boolean getDebug() {
        return debug;
    }

    public void setDebug(Boolean debug) {
        this.debug = debug;
    }

    public Boolean getStream() {
        return isStream;
    }

    public void setStream(Boolean stream) {
        isStream = stream;
    }
}
