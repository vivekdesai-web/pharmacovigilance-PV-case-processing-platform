package com.pvcase.processor.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class MergedCaseData {
    @JsonProperty("case_id")
    private String caseId;
    
    private Integer version;
    
    @JsonProperty("case_classification")
    private String caseClassification;
    
    @JsonProperty("extracted_at")
    private String extractedAt;
    
    @JsonProperty("source_document")
    private String sourceDocument;
    
    private Map<String, MergedSection> sections;
    
    @JsonProperty("missing_fields")
    private List<String> missingFields;

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getCaseClassification() { return caseClassification; }
    public void setCaseClassification(String caseClassification) { this.caseClassification = caseClassification; }

    public String getExtractedAt() { return extractedAt; }
    public void setExtractedAt(String extractedAt) { this.extractedAt = extractedAt; }

    public String getSourceDocument() { return sourceDocument; }
    public void setSourceDocument(String sourceDocument) { this.sourceDocument = sourceDocument; }

    public Map<String, MergedSection> getSections() { return sections; }
    public void setSections(Map<String, MergedSection> sections) { this.sections = sections; }

    public List<String> getMissingFields() { return missingFields; }
    public void setMissingFields(List<String> missingFields) { this.missingFields = missingFields; }
}
