package com.example.loan;

import com.example.loan.model.Applicant;
import com.example.loan.model.LoanApplication;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.StatelessKieSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanRulesTest {
    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();

    @Test
    void minorIsRejected() {
        KieSession s = CONTAINER.newKieSession("loanSession");
        try {
            LoanApplication app = new LoanApplication(new Applicant("Sam", 16, 800), 1_000);
            s.insert(app);
            s.fireAllRules(100);
            assertFalse(app.isApproved());
            assertEquals("Applicant is a minor", app.getReason());
        } finally {
            s.dispose();
        }
    }

    @Test
    void goodCreditModestAmountIsApproved() {
        KieSession s = CONTAINER.newKieSession("loanSession");
        try {
            LoanApplication app = new LoanApplication(new Applicant("Ana", 34, 740), 20_000);
            s.insert(app);
            int fired = s.fireAllRules(100);
            assertEquals(1, fired);
            assertTrue(app.isApproved());
            assertEquals("Auto-approved", app.getReason());
        } finally {
            s.dispose();
        }
    }

    @Test
    void largeAmountOrLowerScoreRequiresManualReview() {
        StatelessKieSession stateless = CONTAINER.newStatelessKieSession("loanStatelessSession");
        LoanApplication highAmount = new LoanApplication(new Applicant("Ana", 34, 740), 75_000);
        LoanApplication lowScore = new LoanApplication(new Applicant("Lee", 40, 620), 10_000);

        stateless.execute(List.of(highAmount, lowScore));

        assertFalse(highAmount.isApproved());
        assertEquals("Manual review required", highAmount.getReason());
        assertFalse(lowScore.isApproved());
        assertEquals("Manual review required", lowScore.getReason());
    }
}
