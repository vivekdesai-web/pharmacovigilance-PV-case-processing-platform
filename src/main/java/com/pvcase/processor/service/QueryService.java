package com.pvcase.processor.service;

import com.pvcase.processor.model.QueryData;
import com.pvcase.processor.model.QueryRequest;
import com.pvcase.processor.model.QueryStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Service
public class QueryService {

    private final List<QueryData> queryStore = new CopyOnWriteArrayList<>();

    public QueryData createQuery(QueryRequest req) {
        QueryData q = new QueryData();
        q.setId(UUID.randomUUID().toString());
        q.setCaseId(req.getCaseId());
        q.setFieldPath(req.getFieldPath());
        q.setQuestion(req.getQuestion());
        q.setStatus(QueryStatus.OPEN);
        q.setCreatedAt(Instant.now().toString());
        queryStore.add(q);
        return q;
    }

    public List<QueryData> getQueries(String caseId) {
        return queryStore.stream()
                .filter(q -> q.getCaseId().equals(caseId))
                .collect(Collectors.toList());
    }
}
