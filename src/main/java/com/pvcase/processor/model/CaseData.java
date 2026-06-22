package com.pvcase.processor.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class CaseData {
    @JsonProperty("case_id")
    private String caseId;
    
    private Integer version;
    
    @JsonProperty("case_classification")
    private String caseClassification;
    
    @JsonProperty("extracted_at")
    private String extractedAt;
    
    @JsonProperty("source_document")
    private String sourceDocument;
    
    private Map<String, Section> sections;
    
    @JsonProperty("missing_fields")
    private List<String> missingFields;

    public CaseData() {}

    public CaseData(String caseId, Integer version, String caseClassification, String extractedAt, String sourceDocument, Map<String, Section> sections, List<String> missingFields) {
        this.caseId = caseId;
        this.version = version;
        this.caseClassification = caseClassification;
        this.extractedAt = extractedAt;
        this.sourceDocument = sourceDocument;
        this.sections = sections;
        this.missingFields = missingFields;
    }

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

    public Map<String, Section> getSections() { return sections; }
    public void setSections(Map<String, Section> sections) { this.sections = sections; }

    public List<String> getMissingFields() { return missingFields; }
    public void setMissingFields(List<String> missingFields) { this.missingFields = missingFields; }
}
