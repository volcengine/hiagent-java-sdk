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

import java.util.List;
import java.util.Map;

public class QueryResponse extends AbstractResponse {

    @SerializedName("Results")
    private List<Result> results = null;

    @SerializedName("Metadata")
    private Metadata metadata;

    @SerializedName("ModelUsageInfo")
    private Map<String, UsageInfo> modelUsageInfo;

    public List<Result> getResults() {
        return results;
    }

    public void setResults(List<Result> results) {
        this.results = results;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public Map<String, UsageInfo> getModelUsageInfo() {
        return modelUsageInfo;
    }

    public static class Result {
        @SerializedName("DatasetID")
        private String datasetID = null;

        @SerializedName("DatasetName")
        private String datasetName = null;

        @SerializedName("DocumentID")
        private String documentID = null;

        @SerializedName("DocumentName")
        private String documentName = null;

        @SerializedName("SegmentID")
        private String segmentID = null;

        @SerializedName("Content")
        private String content = null;

        @SerializedName("Score")
        private Double score = null;

        @SerializedName("OrientationContent")
        private OrientationContent orientationContent;

        @SerializedName("VideoAudioInfo")
        private VideoAudioInfo videoAudioInfo;

        @SerializedName("DocumentLabels")
        private List<DocumentLabel> documentLabels;

        public OrientationContent getOrientationContent() {
            return orientationContent;
        }

        public VideoAudioInfo getVideoAudioInfo() {
            return videoAudioInfo;
        }

        public List<DocumentLabel> getDocumentLabels() {
            return documentLabels;
        }

        public String getDatasetID() {
            return datasetID;
        }

        public String getDatasetName() {
            return datasetName;
        }

        public String getDocumentID() {
            return documentID;
        }

        public String getDocumentName() {
            return documentName;
        }

        public String getSegmentID() {
            return segmentID;
        }

        public String getContent() {
            return content;
        }

        public Double getScore() {
            return score;
        }

        public void setDatasetID(String datasetID) {
            this.datasetID = datasetID;
        }

        public void setDatasetName(String datasetName) {
            this.datasetName = datasetName;
        }

        public void setDocumentID(String documentID) {
            this.documentID = documentID;
        }

        public void setDocumentName(String documentName) {
            this.documentName = documentName;
        }

        public void setSegmentID(String segmentID) {
            this.segmentID = segmentID;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public void setScore(Double score) {
            this.score = score;
        }
    }

    public static class Metadata {
        @SerializedName("OriginalKeywords")
        private String originalKeywords;

        @SerializedName("Keywords")
        private String keywords;

        @SerializedName("MetadataFilter")
        private String metadataFilter;

        @SerializedName("MultimodalQueryURLs")
        private List<String> multimodalQueryURLs;

        public String getOriginalKeywords() {
            return originalKeywords;
        }

        public String getKeywords() {
            return keywords;
        }

        public String getMetadataFilter() {
            return metadataFilter;
        }

        public List<String> getMultimodalQueryURLs() {
            return multimodalQueryURLs;
        }
    }

    public static class UsageInfo {
        @SerializedName("PromptTokens")
        private Long promptTokens;

        @SerializedName("CompletionTokens")
        private Long completionTokens;

        @SerializedName("TotalTokens")
        private Long totalTokens;

        public Long getPromptTokens() {
            return promptTokens;
        }

        public Long getCompletionTokens() {
            return completionTokens;
        }

        public Long getTotalTokens() {
            return totalTokens;
        }
    }

    public static class OrientationContent {
        @SerializedName("Content")
        private ContentItem content;

        @SerializedName("Height")
        private Double height;

        @SerializedName("Width")
        private Double width;

        @SerializedName("TotalPage")
        private Long totalPage;

        public ContentItem getContent() {
            return content;
        }

        public Double getHeight() {
            return height;
        }

        public Double getWidth() {
            return width;
        }

        public Long getTotalPage() {
            return totalPage;
        }
    }

    public static class ContentItem {
        @SerializedName("Type")
        private String type;

        @SerializedName("Content")
        private String content;

        @SerializedName("Orientations")
        private List<Orientation> orientations;

        public String getType() {
            return type;
        }

        public String getContent() {
            return content;
        }

        public List<Orientation> getOrientations() {
            return orientations;
        }
    }

    public static class Orientation {
        @SerializedName("PageNumber")
        private Long pageNumber;

        @SerializedName("Rects")
        private List<Double> rects;

        public Long getPageNumber() {
            return pageNumber;
        }

        public List<Double> getRects() {
            return rects;
        }
    }

    public static class VideoAudioInfo {
        @SerializedName("Duration")
        private Double duration;

        @SerializedName("RawFileUrl")
        private String rawFileUrl;

        @SerializedName("AsrFileUrl")
        private String asrFileUrl;

        @SerializedName("FrameUrls")
        private List<String> frameUrls;

        @SerializedName("FirstLastFrameUrls")
        private List<String> firstLastFrameUrls;

        @SerializedName("Speakers")
        private List<String> speakers;

        @SerializedName("AsrDetails")
        private List<AsrDetail> asrDetails;

        @SerializedName("StartTime")
        private Double startTime;

        @SerializedName("EndTime")
        private Double endTime;

        public Double getDuration() {
            return duration;
        }

        public String getRawFileUrl() {
            return rawFileUrl;
        }

        public String getAsrFileUrl() {
            return asrFileUrl;
        }

        public List<String> getFrameUrls() {
            return frameUrls;
        }

        public List<String> getFirstLastFrameUrls() {
            return firstLastFrameUrls;
        }

        public List<String> getSpeakers() {
            return speakers;
        }

        public List<AsrDetail> getAsrDetails() {
            return asrDetails;
        }

        public Double getStartTime() {
            return startTime;
        }

        public Double getEndTime() {
            return endTime;
        }
    }

    public static class AsrDetail {
        @SerializedName("Text")
        private String text;

        @SerializedName("Start")
        private Double start;

        @SerializedName("End")
        private Double end;

        @SerializedName("Speakers")
        private List<String> speakers;

        public String getText() {
            return text;
        }

        public Double getStart() {
            return start;
        }

        public Double getEnd() {
            return end;
        }

        public List<String> getSpeakers() {
            return speakers;
        }
    }

    public static class DocumentLabel {
        @SerializedName("Name")
        private String name;

        @SerializedName("Description")
        private String description;

        @SerializedName("Type")
        private Integer type;

        @SerializedName("Value")
        private String value;

        @SerializedName("Overwrite")
        private Boolean overwrite;

        @SerializedName("EnableFilter")
        private Boolean enableFilter;

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public Integer getType() {
            return type;
        }

        public String getValue() {
            return value;
        }

        public Boolean getOverwrite() {
            return overwrite;
        }

        public Boolean getEnableFilter() {
            return enableFilter;
        }
    }
}
