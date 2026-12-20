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

import java.util.List;
import java.util.Map;

public class QueryRequest {

    @SerializedName("WorkspaceID")
    private String workspaceID = null;

    @SerializedName("DatasetIds")
    private List<String> datasetIDs = null;

    @SerializedName("Keywords")
    private List<String> keywords = null;

    @SerializedName("TopK")
    private Integer topK = null;

    @SerializedName("ScoreThreshold")
    private Double scoreThreshold = null;

    @SerializedName("RerankID")
    private String rerankID = null;

    @SerializedName("Expand")
    private Boolean expand = null;

    @SerializedName("ExpandNum")
    private Integer expandNum = null;

    @SerializedName("Type")
    private Integer type = null;

    @SerializedName("RetrievalSearchMethod")
    private Integer retrievalSearchMethod = null;

    @SerializedName("DocumentIDs")
    private Map<String, List<String>> documentIDs;

    @SerializedName("MultimodalQueryURLs")
    private List<String> multimodalQueryURLs;

    @SerializedName("ReturnVideoFrames")
    private Boolean returnVideoFrames;

    @SerializedName("EnableDocumentAggregateSort")
    private Boolean enableDocumentAggregateSort;

    @SerializedName("OriginalKeywords")
    private List<String> originalKeywords;

    @SerializedName("Metadata")
    private Map<String, String> metadata;

    @SerializedName("DatasetsInfo")
    private List<DatasetInfo> datasetsInfo;

    @SerializedName("RerankModel")
    private RerankModel rerankModel;

    @SerializedName("RerankWeights")
    private Weights rerankWeights;

    @SerializedName("UserInfo")
    private UserInfo userInfo;

    public String getWorkspaceID() {
        return workspaceID;
    }

    public List<String> getDatasetIDs() {
        return datasetIDs;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public Integer getTopK() {
        return topK;
    }

    public Double getScoreThreshold() {
        return scoreThreshold;
    }

    public String getRerankID() {
        return rerankID;
    }

    public Boolean getExpand() {
        return expand;
    }

    public Integer getExpandNum() {
        return expandNum;
    }

    public Integer getType() {
        return type;
    }

    public Integer getRetrievalSearchMethod() {
        return retrievalSearchMethod;
    }

    public void setWorkspaceID(String workspaceID) {
        this.workspaceID = workspaceID;
    }

    public void setDatasetIDs(List<String> datasetIDs) {
        this.datasetIDs = datasetIDs;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public void setTopK(Integer topK) {
        this.topK = topK;
    }

    public void setScoreThreshold(Double scoreThreshold) {
        this.scoreThreshold = scoreThreshold;
    }

    public void setRerankID(String rerankID) {
        this.rerankID = rerankID;
    }

    public void setExpand(Boolean expand) {
        this.expand = expand;
    }

    public void setExpandNum(Integer expandNum) {
        this.expandNum = expandNum;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public void setRetrievalSearchMethod(Integer retrievalSearchMethod) {
        this.retrievalSearchMethod = retrievalSearchMethod;
    }

    public UserInfo getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
    }

    public Map<String, List<String>> getDocumentIDs() {
        return documentIDs;
    }

    public void setDocumentIDs(Map<String, List<String>> documentIDs) {
        this.documentIDs = documentIDs;
    }

    public List<String> getMultimodalQueryURLs() {
        return multimodalQueryURLs;
    }

    public void setMultimodalQueryURLs(List<String> multimodalQueryURLs) {
        this.multimodalQueryURLs = multimodalQueryURLs;
    }

    public Boolean getReturnVideoFrames() {
        return returnVideoFrames;
    }

    public void setReturnVideoFrames(Boolean returnVideoFrames) {
        this.returnVideoFrames = returnVideoFrames;
    }

    public Boolean getEnableDocumentAggregateSort() {
        return enableDocumentAggregateSort;
    }

    public void setEnableDocumentAggregateSort(Boolean enableDocumentAggregateSort) {
        this.enableDocumentAggregateSort = enableDocumentAggregateSort;
    }

    public List<String> getOriginalKeywords() {
        return originalKeywords;
    }

    public void setOriginalKeywords(List<String> originalKeywords) {
        this.originalKeywords = originalKeywords;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public List<DatasetInfo> getDatasetsInfo() {
        return datasetsInfo;
    }

    public void setDatasetsInfo(List<DatasetInfo> datasetsInfo) {
        this.datasetsInfo = datasetsInfo;
    }

    public RerankModel getRerankModel() {
        return rerankModel;
    }

    public void setRerankModel(RerankModel rerankModel) {
        this.rerankModel = rerankModel;
    }

    public Weights getRerankWeights() {
        return rerankWeights;
    }

    public void setRerankWeights(Weights rerankWeights) {
        this.rerankWeights = rerankWeights;
    }

    public static class UserInfo {
        @SerializedName("UserID")
        private String userID;

        @SerializedName("UserChannel")
        private String userChannel;

        public String getUserID() {
            return userID;
        }

        public void setUserID(String userID) {
            this.userID = userID;
        }

        public String getUserChannel() {
            return userChannel;
        }

        public void setUserChannel(String userChannel) {
            this.userChannel = userChannel;
        }
    }

    public static class DatasetInfo {
        @SerializedName("DatasetID")
        private String datasetID;

        @SerializedName("DatasetFilterParams")
        private List<DatasetFilterParam> datasetFilterParams;

        @SerializedName("MetadataFilter")
        private MetadataFilter metadataFilter;

        @SerializedName("ExcludeLabels")
        private List<String> excludeLabels;

        public List<DatasetFilterParam> getDatasetFilterParams() {
            return datasetFilterParams;
        }

        public void setDatasetFilterParams(List<DatasetFilterParam> datasetFilterParams) {
            this.datasetFilterParams = datasetFilterParams;
        }

        public String getDatasetID() {
            return datasetID;
        }

        public void setDatasetID(String datasetID) {
            this.datasetID = datasetID;
        }

        public MetadataFilter getMetadataFilter() {
            return metadataFilter;
        }

        public void setMetadataFilter(MetadataFilter metadataFilter) {
            this.metadataFilter = metadataFilter;
        }

        public List<String> getExcludeLabels() {
            return excludeLabels;
        }

        public void setExcludeLabels(List<String> excludeLabels) {
            this.excludeLabels = excludeLabels;
        }
    }

    public static class DatasetFilterParam {
        @SerializedName("Name")
        private String name;

        @SerializedName("Value")
        private String value;

        @SerializedName("Type")
        private Integer type;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }
    }

    public static class MetadataFilter {
        @SerializedName("Operator")
        private Integer operator;

        @SerializedName("Expressions")
        private List<Comparison> expressions;

        public Integer getOperator() {
            return operator;
        }

        public void setOperator(Integer operator) {
            this.operator = operator;
        }

        public List<Comparison> getExpressions() {
            return expressions;
        }

        public void setExpressions(List<Comparison> expressions) {
            this.expressions = expressions;
        }
    }

    public static class Comparison {
        @SerializedName("Field")
        private String field;

        @SerializedName("Comparator")
        private Integer comparator;

        @SerializedName("Value")
        private Value value;

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public Integer getComparator() {
            return comparator;
        }

        public void setComparator(Integer comparator) {
            this.comparator = comparator;
        }

        public Value getValue() {
            return value;
        }

        public void setValue(Value value) {
            this.value = value;
        }
    }

    public static class Value {
        @SerializedName("StringValue")
        private String stringValue;

        @SerializedName("IntValue")
        private Integer intValue;

        @SerializedName("FloatValue")
        private Double floatValue;

        @SerializedName("BoolValue")
        private Boolean boolValue;

        public String getStringValue() {
            return stringValue;
        }

        public void setStringValue(String stringValue) {
            this.stringValue = stringValue;
        }

        public Integer getIntValue() {
            return intValue;
        }

        public void setIntValue(Integer intValue) {
            this.intValue = intValue;
        }

        public Double getFloatValue() {
            return floatValue;
        }

        public void setFloatValue(Double floatValue) {
            this.floatValue = floatValue;
        }

        public Boolean getBoolValue() {
            return boolValue;
        }

        public void setBoolValue(Boolean boolValue) {
            this.boolValue = boolValue;
        }
    }

    public static class RerankModel {
        @SerializedName("Provider")
        private String provider;

        @SerializedName("Name")
        private String name;

        @SerializedName("Id")
        private String id;

        @SerializedName("Metadata")
        private Map<String, String> metadata;

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Map<String, String> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, String> metadata) {
            this.metadata = metadata;
        }
    }

    public static class Weights {
        @SerializedName("VectorWeight")
        private Double vectorWeight;

        @SerializedName("KeywordWeight")
        private Double keywordWeight;

        public Double getVectorWeight() {
            return vectorWeight;
        }

        public void setVectorWeight(Double vectorWeight) {
            this.vectorWeight = vectorWeight;
        }

        public Double getKeywordWeight() {
            return keywordWeight;
        }

        public void setKeywordWeight(Double keywordWeight) {
            this.keywordWeight = keywordWeight;
        }
    }
}
