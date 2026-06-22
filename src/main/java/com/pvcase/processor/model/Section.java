package com.pvcase.processor.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.HashMap;
import java.util.Map;

public class Section {
    private Map<String, FieldData> fields = new HashMap<>();

    @JsonAnySetter
    public void addField(String name, FieldData data) {
        this.fields.put(name, data);
    }

    @JsonAnyGetter
    public Map<String, FieldData> getFields() {
        return fields;
    }

    public FieldData getField(String name) {
        return fields.get(name);
    }

    public void setFields(Map<String, FieldData> fields) {
        this.fields = fields;
    }
}
