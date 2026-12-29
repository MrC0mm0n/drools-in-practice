package com.example.loan.api;

import com.example.loan.model.LoanApplication;
import com.example.loan.model.LoanDecision;
import com.example.loan.service.LoanDecisionService;
import com.example.loan.service.LoanDmnService;
import com.example.loan.service.LoanUnitService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanDecisionService decisionService;
    private final LoanUnitService unitService;
    private final LoanDmnService dmnService;

    public LoanController(LoanDecisionService decisionService,
                          LoanUnitService unitService,
                          LoanDmnService dmnService) {
        this.decisionService = decisionService;
        this.unitService = unitService;
        this.dmnService = dmnService;
    }

    @PostMapping("/decisions")
    public LoanDecision decide(@Valid @RequestBody LoanApplication app) {
        return decisionService.decide(app);
    }

    @PostMapping("/unit/decisions")
    public List<LoanApplication> decideWithUnit(@Valid @RequestBody List<LoanApplication> apps) {
        return unitService.approve(apps);
    }

    @PostMapping("/dmn/decisions")
    public Map<String, Object> decideWithDmn(@Valid @RequestBody LoanApplication app) {
        return dmnService.evaluate(app);
    }
}
