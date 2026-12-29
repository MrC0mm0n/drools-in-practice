package com.example.loan.unit;

import com.example.loan.model.LoanApplication;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

public class LoanUnit implements RuleUnitData {
    private final DataStore<LoanApplication> applications;
    private int maxAmount = 50_000;

    public LoanUnit() {
        this(DataSource.createStore());
    }

    public LoanUnit(DataStore<LoanApplication> applications) {
        this.applications = applications;
    }

    public DataStore<LoanApplication> getApplications() {
        return applications;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(int maxAmount) {
        this.maxAmount = maxAmount;
    }
}
