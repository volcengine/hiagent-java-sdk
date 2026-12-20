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
import com.volcengine.model.AbstractResponse;

public class GetArchivedToolResponse extends AbstractResponse {

    @SerializedName("PluginID")
    private String pluginID;

    @SerializedName("Name")
    private String name;

    @SerializedName("Description")
    private String description;

    @SerializedName("InputSchema")
    private FieldDefinition inputSchema;

    @SerializedName("OutputSchema")
    private FieldDefinition outputSchema;

    @SerializedName("InputSchemaJSON")
    private String inputSchemaJSON;

    @SerializedName("OutputSchemaJSON")
    private String outputSchemaJSON;

    public String getPluginID() {
        return pluginID;
    }

    public void setPluginID(String pluginID) {
        this.pluginID = pluginID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public FieldDefinition getInputSchema() {
        return inputSchema;
    }

    public void setInputSchema(FieldDefinition inputSchema) {
        this.inputSchema = inputSchema;
    }

    public FieldDefinition getOutputSchema() {
        return outputSchema;
    }

    public String getInputSchemaJSON() {
        return inputSchemaJSON;
    }

    public String getOutputSchemaJSON() {
        return outputSchemaJSON;
    }
}
