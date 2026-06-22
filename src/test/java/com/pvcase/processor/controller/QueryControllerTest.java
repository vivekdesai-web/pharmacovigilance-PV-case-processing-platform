package com.pvcase.processor.controller;

import com.pvcase.processor.model.CaseData;
import com.pvcase.processor.model.QueryData;
import com.pvcase.processor.model.QueryRequest;
import com.pvcase.processor.model.QueryStatus;
import com.pvcase.processor.service.CaseService;
import com.pvcase.processor.service.QueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueryControllerTest {

    private QueryService queryService;
    private CaseService caseService;
    private QueryController queryController;

    @BeforeEach
    void setUp() {
        queryService = Mockito.mock(QueryService.class);
        caseService = Mockito.mock(CaseService.class);
        queryController = new QueryController(queryService, caseService);
    }

    @Test
    void testGetQueries_MalformedCaseId() {
        ResponseEntity<?> response = queryController.getQueries("");
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ResponseEntity<?> responseNull = queryController.getQueries(null);
        assertEquals(HttpStatus.BAD_REQUEST, responseNull.getStatusCode());
    }

    @Test
    void testCreateQuery_ValidRequest() {
        QueryRequest req = new QueryRequest();
        req.setCaseId("CASE-123");
        req.setFieldPath("patient.age");
        req.setQuestion("Is this correct?");

        QueryData mockData = new QueryData();
        mockData.setId("q-123");
        mockData.setStatus(QueryStatus.OPEN);

        Mockito.when(caseService.getCase("CASE-123")).thenReturn(new CaseData());
        Mockito.when(queryService.createQuery(Mockito.any(QueryRequest.class))).thenReturn(mockData);

        ResponseEntity<QueryData> response = queryController.createQuery(req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("q-123", response.getBody().getId());
    }
}
