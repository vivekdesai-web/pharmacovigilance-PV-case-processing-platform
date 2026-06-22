package com.pvcase.processor.controller;

import com.pvcase.processor.exception.ResourceNotFoundException;
import com.pvcase.processor.model.CaseData;
import com.pvcase.processor.model.MergedCaseData;
import com.pvcase.processor.service.CaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cases")
public class CaseController {

    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @GetMapping("/{caseId}")
    public ResponseEntity<CaseData> getCase(@PathVariable String caseId) {
        if (caseId == null || caseId.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        CaseData caseData = caseService.getCase(caseId);
        if (caseData == null) {
            throw new ResourceNotFoundException("Case not found: " + caseId);
        }
        return ResponseEntity.ok(caseData);
    }

    @GetMapping
    public ResponseEntity<List<CaseData>> getAllCases() {
        return ResponseEntity.ok(caseService.getAllCases());
    }

    @PutMapping("/{caseId}")
    public ResponseEntity<Void> restoreCase(@PathVariable String caseId, @RequestBody CaseData caseData) {
        caseService.restoreCase(caseId, caseData);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{caseId}/follow-ups")
    public ResponseEntity<MergedCaseData> addFollowUp(@PathVariable String caseId, @RequestBody CaseData followUp) {
        MergedCaseData merged = caseService.mergeFollowUp(caseId, followUp);
        return ResponseEntity.ok(merged);
    }
}
