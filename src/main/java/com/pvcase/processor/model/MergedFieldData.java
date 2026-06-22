package com.pvcase.processor.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MergedFieldData {
    private Object value;
    private Double confidence;
    private String source;
    
    private String status;
    
    @JsonProperty("previous_value")
    private Object previousValue;

    @JsonProperty("requires_review")
    private Boolean requiresReview;

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Object getPreviousValue() { return previousValue; }
    public void setPreviousValue(Object previousValue) { this.previousValue = previousValue; }

    public Boolean getRequiresReview() { return requiresReview; }
    public void setRequiresReview(Boolean requiresReview) { this.requiresReview = requiresReview; }
}
