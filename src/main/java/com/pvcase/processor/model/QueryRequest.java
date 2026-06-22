package com.pvcase.processor.model;

public class QueryRequest {
    private String caseId;
    private String fieldPath;
    private String question;

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }

    public String getFieldPath() { return fieldPath; }
    public void setFieldPath(String fieldPath) { this.fieldPath = fieldPath; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
}
