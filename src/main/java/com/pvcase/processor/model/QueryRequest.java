package com.pvcase.processor.model;

import jakarta.validation.constraints.NotBlank;

public class QueryRequest {
    @NotBlank(message = "caseId cannot be blank")
    private String caseId;
    
    @NotBlank(message = "fieldPath cannot be blank")
    private String fieldPath;
    
    @NotBlank(message = "question cannot be blank")
    private String question;

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }

    public String getFieldPath() { return fieldPath; }
    public void setFieldPath(String fieldPath) { this.fieldPath = fieldPath; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
}
