package com.example.dmn;

import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieRuntimeFactory;
import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNMessage;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNResult;
import org.kie.dmn.api.core.DMNRuntime;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanDmnTest {
    private static final String NAMESPACE = "https://example.com/dmn/loan";
    private static final String MODEL_NAME = "Loan approval";

    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();
    private static final DMNRuntime DMN =
            KieRuntimeFactory.of(CONTAINER.getKieBase("dmnKBase")).get(DMNRuntime.class);

    @Test
    void approvesLowRiskApplicantAndCalculatesMonthlyPayment() {
        DMNModel model = DMN.getModel(NAMESPACE, MODEL_NAME);
        DMNContext ctx = DMN.newContext();
        ctx.set("Applicant", Map.of(
                "Age", 34,
                "Credit score", 780,
                "Debt to income", 0.28
        ));
        ctx.set("Requested amount", 20_000);

        DMNResult result = DMN.evaluateAll(model, ctx);
        assertFalse(result.hasErrors(), () -> result.getMessages(DMNMessage.Severity.ERROR).toString());
        assertEquals("Low", result.getDecisionResultByName("Risk category").getResult());
        assertEquals("Approved", result.getDecisionResultByName("Approval").getResult());

        BigDecimal payment = (BigDecimal) result.getDecisionResultByName("Estimated monthly payment").getResult();
        assertTrue(payment.compareTo(new BigDecimal("380.00")) > 0);
        assertTrue(payment.compareTo(new BigDecimal("390.00")) < 0);
    }

    @Test
    void rejectsMinorAndHighRiskApplicants() {
        DMNModel model = DMN.getModel(NAMESPACE, MODEL_NAME);

        DMNContext minorCtx = DMN.newContext();
        minorCtx.set("Applicant", Map.of("Age", 16, "Credit score", 780, "Debt to income", 0.20));
        minorCtx.set("Requested amount", 5_000);
        DMNResult minorResult = DMN.evaluateAll(model, minorCtx);
        assertEquals("Rejected", minorResult.getDecisionResultByName("Approval").getResult());

        DMNContext highRiskCtx = DMN.newContext();
        highRiskCtx.set("Applicant", Map.of("Age", 40, "Credit score", 610, "Debt to income", 0.50));
        highRiskCtx.set("Requested amount", 10_000);
        DMNResult highRiskResult = DMN.evaluateAll(model, highRiskCtx);
        assertEquals("High", highRiskResult.getDecisionResultByName("Risk category").getResult());
        assertEquals("Rejected", highRiskResult.getDecisionResultByName("Approval").getResult());
    }

    @Test
    void evaluatesDecisionByNameAndDecisionService() {
        DMNModel model = DMN.getModel(NAMESPACE, MODEL_NAME);
        DMNContext ctx = DMN.newContext();
        ctx.set("Applicant", Map.of("Age", 29, "Credit score", 720, "Debt to income", 0.40));

        DMNResult byName = DMN.evaluateByName(model, ctx, "Risk category");
        assertFalse(byName.hasErrors());
        assertEquals("Medium", byName.getDecisionResultByName("Risk category").getResult());

        DMNResult serviceResult = DMN.evaluateDecisionService(model, ctx, "Scoring service");
        assertFalse(serviceResult.hasErrors());
        assertEquals("Medium", serviceResult.getDecisionResultByName("Risk category").getResult());
    }
}
