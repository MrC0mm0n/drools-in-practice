package com.example.kogito;

import org.kie.dmn.api.core.DMNResult;
import org.kie.kogito.decision.DecisionModel;
import org.kie.kogito.decision.DecisionModels;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ScoringFacade {
    private final DecisionModel model;

    public ScoringFacade(DecisionModels models) {
        this.model = models.getDecisionModel("https://example.com/dmn/loan", "Loan approval");
    }

    public Object approval(Map<String, Object> inputs) {
        DMNResult result = model.evaluateAll(model.newContext(inputs));
        return result.getDecisionResultByName("Approval").getResult();
    }
}
