package com.example.loan;

import com.example.loan.model.LoanApplication;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;
import org.drools.ruleunits.api.SingletonStore;

public class LoanUnit implements RuleUnitData {
    private final DataStore<LoanApplication> applications;
    private final SingletonStore<String> policyVersion;
    private int maxAmount = 50_000;

    public LoanUnit() {
        this(DataSource.createStore());
    }

    public LoanUnit(DataStore<LoanApplication> applications) {
        this.applications = applications;
        this.policyVersion = DataSource.createSingleton();
        this.policyVersion.set("2026.1");
    }

    public DataStore<LoanApplication> getApplications() {
        return applications;
    }

    public SingletonStore<String> getPolicyVersion() {
        return policyVersion;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(int maxAmount) {
        this.maxAmount = maxAmount;
    }
}
