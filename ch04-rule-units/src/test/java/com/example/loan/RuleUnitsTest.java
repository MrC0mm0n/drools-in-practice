package com.example.loan;

import com.example.alarm.AlarmUnit;
import com.example.alarm.model.Alarm;
import com.example.alarm.model.Reading;
import com.example.loan.model.Applicant;
import com.example.loan.model.LoanApplication;
import org.drools.ruleunits.api.RuleUnitInstance;
import org.drools.ruleunits.api.RuleUnitProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleUnitsTest {

    @Test
    void loanUnitApprovesAndRejectsUsingDataStoreAndSingleton() {
        LoanUnit unit = new LoanUnit();
        unit.setMaxAmount(40_000);
        unit.getApplications().add(new LoanApplication(new Applicant("Ana", 34, 740), 20_000));
        unit.getApplications().add(new LoanApplication(new Applicant("Sam", 16, 800), 1_000));
        unit.getApplications().add(new LoanApplication(new Applicant("Pat", 42, 780), 45_000));

        try (RuleUnitInstance<LoanUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(unit)) {
            List<LoanApplication> approved = instance.executeQuery("FindApproved").toList("$a");
            List<LoanApplication> rejected = instance.executeQuery("FindRejected").toList("$a");

            assertEquals(1, approved.size());
            assertEquals("Ana", approved.get(0).getApplicant().getName());
            assertTrue(approved.get(0).getReason().contains("2026.1"));

            assertEquals(2, rejected.size());
        }
    }

    @Test
    void alarmUnitProcessesDataStream() {
        AlarmUnit unit = new AlarmUnit();
        unit.setThreshold(75.0);

        try (RuleUnitInstance<AlarmUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(unit)) {
            unit.getReadings().append(new Reading("S-1", 60.0));
            unit.getReadings().append(new Reading("S-2", 82.5));
            List<Alarm> alarms = instance.executeQuery("FindAlarms").toList("$a");
            assertEquals(1, alarms.size());
            assertEquals("S-2", alarms.get(0).getSensorId());
        }
    }
}
