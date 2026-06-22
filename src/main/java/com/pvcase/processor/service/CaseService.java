package com.pvcase.processor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pvcase.processor.exception.ResourceNotFoundException;
import com.pvcase.processor.model.CaseData;
import com.pvcase.processor.model.FieldData;
import com.pvcase.processor.model.MergedCaseData;
import com.pvcase.processor.model.MergedFieldData;
import com.pvcase.processor.model.MergedSection;
import com.pvcase.processor.model.Section;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaseService {

    private final Map<String, CaseData> caseStore = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream("/case_v1.json");
        if (is != null) {
            CaseData initialCase = mapper.readValue(is, CaseData.class);
            caseStore.put(initialCase.getCaseId(), initialCase);
        }
    }

    public CaseData getCase(String caseId) {
        return caseStore.get(caseId);
    }

    public List<CaseData> getAllCases() {
        return new ArrayList<>(caseStore.values());
    }

    public void restoreCase(String caseId, CaseData caseData) {
        caseStore.put(caseId, caseData);
    }

    public MergedCaseData mergeFollowUp(String caseId, CaseData followUp) {
        CaseData currentCase = caseStore.get(caseId);
        if (currentCase == null) {
            throw new ResourceNotFoundException("Case not found: " + caseId);
        }

        MergedCaseData merged = new MergedCaseData();
        merged.setCaseId(caseId);
        merged.setVersion(currentCase.getVersion() + 1);
        merged.setCaseClassification(followUp.getCaseClassification() != null ? followUp.getCaseClassification() : currentCase.getCaseClassification());
        merged.setExtractedAt(followUp.getExtractedAt());
        merged.setSourceDocument(followUp.getSourceDocument());
        merged.setMissingFields(followUp.getMissingFields());

        Map<String, MergedSection> mergedSections = new HashMap<>();

        Map<String, Section> currentSections = currentCase.getSections() != null ? currentCase.getSections() : new HashMap<>();
        Map<String, Section> followUpSections = followUp.getSections() != null ? followUp.getSections() : new HashMap<>();

        Set<String> allSections = new HashSet<>();
        allSections.addAll(currentSections.keySet());
        allSections.addAll(followUpSections.keySet());

        for (String section : allSections) {
            Section currentSection = currentSections.get(section);
            Section followUpSection = followUpSections.get(section);

            Map<String, FieldData> currentFields = currentSection != null ? currentSection.getFields() : new HashMap<>();
            Map<String, FieldData> followUpFields = followUpSection != null ? followUpSection.getFields() : new HashMap<>();

            MergedSection mergedSection = new MergedSection();
            Set<String> allFields = new HashSet<>();
            allFields.addAll(currentFields.keySet());
            allFields.addAll(followUpFields.keySet());

            for (String field : allFields) {
                FieldData currentFd = currentFields.get(field);
                FieldData followUpFd = followUpFields.get(field);

                MergedFieldData mfd = new MergedFieldData();
                if (currentFd != null && followUpFd != null) {
                    if (Objects.equals(currentFd.getValue(), followUpFd.getValue())) {
                        mfd.setStatus("unchanged");
                        mfd.setValue(followUpFd.getValue());
                        mfd.setConfidence(followUpFd.getConfidence());
                        mfd.setSource(followUpFd.getSource());
                    } else {
                        mfd.setStatus("overridden");
                        mfd.setValue(followUpFd.getValue());
                        mfd.setConfidence(followUpFd.getConfidence());
                        mfd.setSource(followUpFd.getSource());
                        mfd.setPreviousValue(currentFd.getValue());
                    }
                } else if (currentFd == null && followUpFd != null) {
                    mfd.setStatus("new");
                    mfd.setValue(followUpFd.getValue());
                    mfd.setConfidence(followUpFd.getConfidence());
                    mfd.setSource(followUpFd.getSource());
                } else if (currentFd != null && followUpFd == null) {
                    // Reason documented: Retain field if it's in stored version but not in follow-up.
                    mfd.setStatus("retained");
                    mfd.setValue(currentFd.getValue());
                    mfd.setConfidence(currentFd.getConfidence());
                    mfd.setSource(currentFd.getSource());
                }
                mergedSection.addField(field, mfd);
            }
            mergedSections.put(section, mergedSection);
        }

        merged.setSections(mergedSections);

        // Update current case to the new state
        CaseData newCurrentCase = new CaseData();
        newCurrentCase.setCaseId(merged.getCaseId());
        newCurrentCase.setVersion(merged.getVersion());
        newCurrentCase.setCaseClassification(merged.getCaseClassification());
        newCurrentCase.setExtractedAt(merged.getExtractedAt());
        newCurrentCase.setSourceDocument(merged.getSourceDocument());
        newCurrentCase.setMissingFields(merged.getMissingFields());

        Map<String, Section> newCurrentSections = new HashMap<>();
        for (Map.Entry<String, MergedSection> secEntry : mergedSections.entrySet()) {
            Section newSec = new Section();
            for (Map.Entry<String, MergedFieldData> fEntry : secEntry.getValue().getFields().entrySet()) {
                MergedFieldData m = fEntry.getValue();
                FieldData f = new FieldData();
                f.setValue(m.getValue());
                f.setConfidence(m.getConfidence());
                f.setSource(m.getSource());
                newSec.addField(fEntry.getKey(), f);
            }
            newCurrentSections.put(secEntry.getKey(), newSec);
        }
        newCurrentCase.setSections(newCurrentSections);

        caseStore.put(caseId, newCurrentCase);

        return merged;
    }
}
