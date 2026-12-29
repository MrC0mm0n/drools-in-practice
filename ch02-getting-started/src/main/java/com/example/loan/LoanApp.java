package com.example.loan;

import com.example.loan.model.Applicant;
import com.example.loan.model.LoanApplication;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.StatelessKieSession;

import java.util.List;

public class LoanApp {
    public static void main(String[] args) {
        KieServices ks = KieServices.Factory.get();
        KieContainer container = ks.getKieClasspathContainer();

        // Stateful session example
        KieSession session = container.newKieSession("loanSession");
        try {
            LoanApplication app = new LoanApplication(new Applicant("Ana", 34, 740), 20_000);
            session.insert(app);
            int fired = session.fireAllRules();
            System.out.println(fired + " rule(s) fired; approved=" + app.isApproved() + ", reason=" + app.getReason());
        } finally {
            session.dispose();
        }

        // Stateless session example
        StatelessKieSession stateless = container.newStatelessKieSession("loanStatelessSession");
        List<LoanApplication> batch = List.of(
                new LoanApplication(new Applicant("Sam", 16, 800), 1_000),
                new LoanApplication(new Applicant("Lee", 40, 620), 15_000),
                new LoanApplication(new Applicant("Maya", 29, 760), 45_000)
        );
        stateless.execute(batch);
        batch.forEach(System.out::println);
    }
}
