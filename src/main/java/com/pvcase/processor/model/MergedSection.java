package com.pvcase.processor.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.HashMap;
import java.util.Map;

public class MergedSection {
    private Map<String, MergedFieldData> fields = new HashMap<>();

    @JsonAnySetter
    public void addField(String name, MergedFieldData data) {
        this.fields.put(name, data);
    }

    @JsonAnyGetter
    public Map<String, MergedFieldData> getFields() {
        return fields;
    }

    public MergedFieldData getField(String name) {
        return fields.get(name);
    }

    public void setFields(Map<String, MergedFieldData> fields) {
        this.fields = fields;
    }
}
