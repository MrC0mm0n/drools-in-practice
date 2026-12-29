package com.example.loan;

import com.example.loan.model.Applicant;
import com.example.loan.model.LoanApplication;
import org.drools.ruleunits.api.RuleUnitInstance;
import org.drools.ruleunits.api.RuleUnitProvider;

import java.util.List;

public class RuleUnitMain {
    public static void main(String[] args) {
        LoanUnit unit = new LoanUnit();
        unit.getApplications().add(new LoanApplication(new Applicant("Ana", 34, 740), 20_000));
        unit.getApplications().add(new LoanApplication(new Applicant("Sam", 16, 800), 1_000));

        try (RuleUnitInstance<LoanUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(unit)) {
            List<LoanApplication> approved = instance.executeQuery("FindApproved").toList("$a");
            System.out.println("Approved count: " + approved.size());
        }
    }
}
