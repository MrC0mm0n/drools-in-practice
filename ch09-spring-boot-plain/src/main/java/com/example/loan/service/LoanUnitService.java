package com.example.loan.service;

import com.example.loan.config.LoanRuleProperties;
import com.example.loan.model.LoanApplication;
import com.example.loan.unit.LoanUnit;
import org.drools.ruleunits.api.RuleUnitInstance;
import org.drools.ruleunits.api.RuleUnitProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanUnitService {
    private final LoanRuleProperties props;

    public LoanUnitService(LoanRuleProperties props) {
        this.props = props;
    }

    public List<LoanApplication> approve(List<LoanApplication> apps) {
        LoanUnit unit = new LoanUnit();
        unit.setMaxAmount(props.maxAmount());
        apps.forEach(unit.getApplications()::add);
        try (RuleUnitInstance<LoanUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(unit)) {
            return instance.executeQuery("FindApproved").toList("$a");
        }
    }
}
