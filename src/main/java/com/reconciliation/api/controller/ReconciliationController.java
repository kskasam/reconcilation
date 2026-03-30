package com.reconciliation.api.controller;

import com.reconciliation.api.dto.TableReconciliationRequest;
import com.reconciliation.api.dto.TableReconciliationResult;
import com.reconciliation.service.TableReconciliationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/reconciliation", produces = MediaType.APPLICATION_JSON_VALUE)
public class ReconciliationController {

    private final TableReconciliationService tableReconciliationService;

    public ReconciliationController(TableReconciliationService tableReconciliationService) {
        this.tableReconciliationService = tableReconciliationService;
    }

    @PostMapping(path = "/compare", consumes = MediaType.APPLICATION_JSON_VALUE)
    public TableReconciliationResult compare(@Valid @RequestBody TableReconciliationRequest request) {
        return tableReconciliationService.reconcile(request);
    }
}
