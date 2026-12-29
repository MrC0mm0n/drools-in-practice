package com.example.loan.service;

import com.example.loan.model.LoanApplication;
import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNResult;
import org.kie.dmn.api.core.DMNRuntime;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LoanDmnService {
    private static final String NAMESPACE = "https://example.com/dmn/loan";
    private static final String MODEL_NAME = "Loan approval";

    private final DMNRuntime dmnRuntime;

    public LoanDmnService(DMNRuntime dmnRuntime) {
        this.dmnRuntime = dmnRuntime;
    }

    public Map<String, Object> evaluate(LoanApplication app) {
        DMNModel model = dmnRuntime.getModel(NAMESPACE, MODEL_NAME);
        DMNContext ctx = dmnRuntime.newContext();
        ctx.set("Applicant", Map.of(
                "Age", app.getApplicant().getAge(),
                "Credit score", app.getApplicant().getCreditScore(),
                "Debt to income", app.getApplicant().getDebtToIncome()
        ));
        ctx.set("Requested amount", app.getAmount());

        DMNResult result = dmnRuntime.evaluateAll(model, ctx);
        if (result.hasErrors()) {
            throw new IllegalStateException("DMN evaluation errors: " + result.getMessages());
        }
        return Map.of(
                "riskCategory", String.valueOf(result.getDecisionResultByName("Risk category").getResult()),
                "approval", String.valueOf(result.getDecisionResultByName("Approval").getResult())
        );
    }
}
