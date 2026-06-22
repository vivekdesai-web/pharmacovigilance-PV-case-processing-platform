package com.pvcase.processor.service;

import com.pvcase.processor.exception.ResourceNotFoundException;
import com.pvcase.processor.model.CaseData;
import com.pvcase.processor.model.FieldData;
import com.pvcase.processor.model.MergedCaseData;
import com.pvcase.processor.model.Section;
import com.pvcase.processor.model.MergedSection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CaseServiceTest {

    private CaseService caseService;

    @BeforeEach
    void setUp() throws Exception {
        caseService = new CaseService();
        caseService.init();
    }

    @Test
    void testMergeFollowUp_UnchangedField() {
        CaseData stored = caseService.getCase("PV-2026-0451");
        assertNotNull(stored);
        
        CaseData followUp = new CaseData();
        Map<String, Section> sections = new HashMap<>();
        Section patientSection = new Section();
        
        FieldData initials = new FieldData();
        initials.setValue("M.K."); // Same as stored
        initials.setConfidence(0.98);
        initials.setSource("p.2 §1");
        patientSection.addField("initials", initials);
        
        sections.put("patient", patientSection);
        followUp.setSections(sections);
        
        MergedCaseData merged = caseService.mergeFollowUp("PV-2026-0451", followUp);
        
        assertEquals(2, merged.getVersion());
        assertEquals("unchanged", merged.getSections().get("patient").getField("initials").getStatus());
        assertEquals("M.K.", merged.getSections().get("patient").getField("initials").getValue());
    }

    @Test
    void testMergeFollowUp_OverriddenField() {
        CaseData followUp = new CaseData();
        Map<String, Section> sections = new HashMap<>();
        Section patientSection = new Section();
        
        FieldData age = new FieldData();
        age.setValue("63"); // Overridden from 62
        age.setConfidence(0.95);
        age.setSource("p.2 §2");
        patientSection.addField("age", age);
        
        sections.put("patient", patientSection);
        followUp.setSections(sections);
        
        MergedCaseData merged = caseService.mergeFollowUp("PV-2026-0451", followUp);
        
        assertEquals("overridden", merged.getSections().get("patient").getField("age").getStatus());
        assertEquals("63", merged.getSections().get("patient").getField("age").getValue());
        assertEquals("62", merged.getSections().get("patient").getField("age").getPreviousValue());
    }

    @Test
    void testMergeFollowUp_NewField() {
        CaseData followUp = new CaseData();
        Map<String, Section> sections = new HashMap<>();
        Section patientSection = new Section();
        
        FieldData height = new FieldData();
        height.setValue("180cm"); // New
        height.setConfidence(0.90);
        height.setSource("p.2 §1");
        patientSection.addField("height", height);
        
        sections.put("patient", patientSection);
        followUp.setSections(sections);
        
        MergedCaseData merged = caseService.mergeFollowUp("PV-2026-0451", followUp);
        
        assertEquals("new", merged.getSections().get("patient").getField("height").getStatus());
        assertEquals("180cm", merged.getSections().get("patient").getField("height").getValue());
    }
    
    @Test
    void testMergeFollowUp_RetainedField() {
        CaseData followUp = new CaseData();
        Map<String, Section> sections = new HashMap<>();
        // Empty follow-up sections means all stored fields should be retained
        followUp.setSections(sections);
        
        MergedCaseData merged = caseService.mergeFollowUp("PV-2026-0451", followUp);
        
        assertEquals("retained", merged.getSections().get("patient").getField("initials").getStatus());
        assertEquals("M.K.", merged.getSections().get("patient").getField("initials").getValue());
    }

    @Test
    void testMergeFollowUp_RequiresReviewFlag() {
        CaseData followUp = new CaseData();
        Map<String, Section> sections = new HashMap<>();
        Section patientSection = new Section();
        
        FieldData initials = new FieldData();
        initials.setValue("M.K."); // Same value but low confidence
        initials.setConfidence(0.80);
        initials.setSource("p.2 §1");
        patientSection.addField("initials", initials);
        
        sections.put("patient", patientSection);
        followUp.setSections(sections);
        
        MergedCaseData merged = caseService.mergeFollowUp("PV-2026-0451", followUp);
        
        assertEquals("unchanged", merged.getSections().get("patient").getField("initials").getStatus());
        assertTrue(merged.getSections().get("patient").getField("initials").getRequiresReview());
    }
}
