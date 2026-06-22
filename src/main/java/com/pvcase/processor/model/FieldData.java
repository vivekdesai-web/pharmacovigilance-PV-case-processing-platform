package com.pvcase.processor.model;

public class FieldData {
    private Object value;
    private Double confidence;
    private String source;

    public FieldData() {}

    public FieldData(Object value, Double confidence, String source) {
        this.value = value;
        this.confidence = confidence;
        this.source = source;
    }

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
