package com.pvcase.processor.service;

import com.pvcase.processor.model.QueryData;
import com.pvcase.processor.model.QueryRequest;
import com.pvcase.processor.model.QueryStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryServiceTest {

    private QueryService queryService;

    @BeforeEach
    void setUp() {
        queryService = new QueryService();
    }

    @Test
    void testCreateAndGetQuery() {
        QueryRequest req = new QueryRequest();
        req.setCaseId("CASE-123");
        req.setFieldPath("patient.age");
        req.setQuestion("Please verify patient age");

        QueryData result = queryService.createQuery(req);

        assertNotNull(result.getId());
        assertEquals("CASE-123", result.getCaseId());
        assertEquals("patient.age", result.getFieldPath());
        assertEquals("Please verify patient age", result.getQuestion());
        assertEquals(QueryStatus.OPEN, result.getStatus());
        assertNotNull(result.getCreatedAt());

        List<QueryData> queries = queryService.getQueries("CASE-123");
        assertEquals(1, queries.size());
        assertEquals(result.getId(), queries.get(0).getId());

        List<QueryData> emptyQueries = queryService.getQueries("NON-EXISTENT");
        assertTrue(emptyQueries.isEmpty());
    }
}
