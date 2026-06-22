package com.pvcase.processor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pvcase.processor.exception.ResourceNotFoundException;
import com.pvcase.processor.model.CaseData;
import com.pvcase.processor.model.FieldData;
import com.pvcase.processor.model.MergedCaseData;
import com.pvcase.processor.model.MergedFieldData;
import com.pvcase.processor.model.MergedSection;
import com.pvcase.processor.model.Section;
import com.pvcase.processor.model.FieldMergeStatus;
import com.pvcase.processor.constant.AppConstants;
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
        MergedCaseData[] resultHolder = new MergedCaseData[1];

        caseStore.compute(caseId, (key, currentCase) -> {
            if (currentCase == null) {
                throw new ResourceNotFoundException("Case not found: " + caseId);
            }

            MergedCaseData merged = buildMergedCase(caseId, currentCase, followUp);
            resultHolder[0] = merged;
            
            return generateUpdatedCase(merged);
        });

        return resultHolder[0];
    }

    private MergedCaseData buildMergedCase(String caseId, CaseData currentCase, CaseData followUp) {
        MergedCaseData merged = new MergedCaseData();
        merged.setCaseId(caseId);
        merged.setVersion(currentCase.getVersion() + 1);
        merged.setCaseClassification(followUp.getCaseClassification() != null ? followUp.getCaseClassification() : currentCase.getCaseClassification());
        merged.setExtractedAt(followUp.getExtractedAt());
        merged.setSourceDocument(followUp.getSourceDocument());
        merged.setMissingFields(followUp.getMissingFields());

        Map<String, Section> currentSections = currentCase.getSections() != null ? currentCase.getSections() : Collections.emptyMap();
        Map<String, Section> followUpSections = followUp.getSections() != null ? followUp.getSections() : Collections.emptyMap();

        merged.setSections(mergeAllSections(currentSections, followUpSections));
        return merged;
    }

    private Map<String, MergedSection> mergeAllSections(Map<String, Section> currentSections, Map<String, Section> followUpSections) {
        Map<String, MergedSection> mergedSections = new HashMap<>();

        for (Map.Entry<String, Section> currentEntry : currentSections.entrySet()) {
            String sectionName = currentEntry.getKey();
            mergedSections.put(sectionName, mergeSectionFields(currentEntry.getValue(), followUpSections.get(sectionName)));
        }

        for (Map.Entry<String, Section> followUpEntry : followUpSections.entrySet()) {
            String sectionName = followUpEntry.getKey();
            if (!currentSections.containsKey(sectionName)) {
                mergedSections.put(sectionName, mergeSectionFields(null, followUpEntry.getValue()));
            }
        }
        return mergedSections;
    }

    private CaseData generateUpdatedCase(MergedCaseData merged) {
        Map<String, Section> newCurrentSections = new HashMap<>();
        for (Map.Entry<String, MergedSection> secEntry : merged.getSections().entrySet()) {
            Section newSec = new Section();
            for (Map.Entry<String, MergedFieldData> fEntry : secEntry.getValue().getFields().entrySet()) {
                MergedFieldData m = fEntry.getValue();
                newSec.addField(fEntry.getKey(), new FieldData(m.getValue(), m.getConfidence(), m.getSource()));
            }
            newCurrentSections.put(secEntry.getKey(), newSec);
        }

        return new CaseData(
                merged.getCaseId(),
                merged.getVersion(),
                merged.getCaseClassification(),
                merged.getExtractedAt(),
                merged.getSourceDocument(),
                newCurrentSections,
                merged.getMissingFields()
        );
    }

    private MergedSection mergeSectionFields(Section currentSection, Section followUpSection) {
        Map<String, FieldData> currentFields = currentSection != null ? currentSection.getFields() : Collections.emptyMap();
        Map<String, FieldData> followUpFields = followUpSection != null ? followUpSection.getFields() : Collections.emptyMap();

        MergedSection mergedSection = new MergedSection();

        for (Map.Entry<String, FieldData> currentEntry : currentFields.entrySet()) {
            String fieldName = currentEntry.getKey();
            FieldData currentFd = currentEntry.getValue();
            FieldData followUpFd = followUpFields.get(fieldName);
            mergeAndAddField(mergedSection, fieldName, currentFd, followUpFd);
        }

        for (Map.Entry<String, FieldData> followUpEntry : followUpFields.entrySet()) {
            String fieldName = followUpEntry.getKey();
            if (!currentFields.containsKey(fieldName)) {
                mergeAndAddField(mergedSection, fieldName, null, followUpEntry.getValue());
            }
        }

        return mergedSection;
    }

    private void mergeAndAddField(MergedSection mergedSection, String fieldName, FieldData currentFd, FieldData followUpFd) {
        FieldMergeStatus mergeStatus = FieldMergeStatus.determine(currentFd, followUpFd);
        MergedFieldData mfd = mergeStatus.merge(currentFd, followUpFd);

        if (mfd.getConfidence() != null && mfd.getConfidence() < AppConstants.CONFIDENCE_THRESHOLD) {
            mfd.setRequiresReview(true);
        }

        mergedSection.addField(fieldName, mfd);
    }
}
