package com.example.loan.service;

import com.example.loan.config.LoanRuleProperties;
import com.example.loan.model.LoanApplication;
import com.example.loan.model.LoanDecision;
import org.kie.api.KieBase;
import org.kie.api.runtime.KieSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoanDecisionService {
    private static final Logger log = LoggerFactory.getLogger(LoanDecisionService.class);

    private final KieBase kieBase;
    private final LoanRuleProperties props;

    public LoanDecisionService(KieBase kieBase, LoanRuleProperties props) {
        this.kieBase = kieBase;
        this.props = props;
    }

    public LoanDecision decide(LoanApplication app) {
        KieSession session = kieBase.newKieSession();
        try {
            session.setGlobal("log", log);
            session.insert(app);
            session.fireAllRules(props.maxRuleFirings());
            return new LoanDecision(app.isApproved(), app.getReason());
        } finally {
            session.dispose();
        }
    }
}
