package com.pvcase.processor.controller;

import com.pvcase.processor.exception.ResourceNotFoundException;
import com.pvcase.processor.model.QueryData;
import com.pvcase.processor.model.QueryRequest;
import com.pvcase.processor.service.CaseService;
import com.pvcase.processor.service.QueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/queries")
public class QueryController {

    private final QueryService queryService;
    private final CaseService caseService;

    public QueryController(QueryService queryService, CaseService caseService) {
        this.queryService = queryService;
        this.caseService = caseService;
    }

    @PostMapping
    public ResponseEntity<QueryData> createQuery(@RequestBody QueryRequest req) {
        if (req.getCaseId() == null || req.getFieldPath() == null || req.getQuestion() == null) {
            return ResponseEntity.badRequest().build();
        }
        if (caseService.getCase(req.getCaseId()) == null) {
            throw new ResourceNotFoundException("Case not found: " + req.getCaseId());
        }
        QueryData q = queryService.createQuery(req);
        return ResponseEntity.ok(q);
    }

    @GetMapping
    public ResponseEntity<List<QueryData>> getQueries(@RequestParam("caseId") String caseId) {
        if (caseService.getCase(caseId) == null) {
            throw new ResourceNotFoundException("Case not found: " + caseId);
        }
        return ResponseEntity.ok(queryService.getQueries(caseId));
    }
}
