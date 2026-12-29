package com.example.perf;

import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.event.rule.AfterMatchFiredEvent;
import org.kie.api.event.rule.DefaultAgendaEventListener;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieContainerSessionsPool;
import org.kie.api.runtime.KieSession;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerformanceAndObservabilityTest {
    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();

    @Test
    void sessionPoolReusesAndResetsSessions() {
        KieContainerSessionsPool pool = CONTAINER.newKieSessionsPool(4);
        try {
            for (int i = 0; i < 50; i++) {
                KieSession session = pool.newKieSession("perfSession");
                try {
                    Trade trade = new Trade("ACME", "NEW", i % 2 == 0 ? 150_000 : 1_000);
                    session.insert(trade);
                    int fired = session.fireAllRules(100);
                    assertEquals(i % 2 == 0 ? 1 : 0, fired);
                    assertEquals(i % 2 == 0, trade.isFlagged());
                } finally {
                    session.dispose();
                }
            }
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void agendaEventListenerCapturesFiredRuleNames() {
        KieSession session = CONTAINER.newKieSession("perfSession");
        List<String> firedRules = new ArrayList<>();
        try {
            session.addEventListener(new DefaultAgendaEventListener() {
                @Override
                public void afterMatchFired(AfterMatchFiredEvent event) {
                    firedRules.add(event.getMatch().getRule().getName());
                }
            });

            session.insert(new Trade("ACME", "NEW", 250_000));
            session.insert(new Trade("ACME", "CLOSED", 250_000));
            session.fireAllRules(100);

            assertEquals(List.of("Flag large new trades"), firedRules);
        } finally {
            session.dispose();
        }
    }

    @Test
    void hotSwapAtomicallyReplacesKieBase() {
        HotSwappableRuleEngine engine = new HotSwappableRuleEngine(CONTAINER.getKieBase("perfKBase"));

        Trade before = new Trade("ACME", "NEW", 50_000);
        KieSession s1 = engine.getCurrent().newKieSession();
        try {
            s1.insert(before);
            s1.fireAllRules(100);
            assertFalse(before.isFlagged());
        } finally {
            s1.dispose();
        }

        engine.reloadFromDrl("src/main/resources/com/example/perf/perf.drl", """
                package com.example.perf;
                import com.example.perf.Trade;
                rule "Flag smaller new trades"
                when
                    $t : Trade( status == "NEW", amount >= 10000, flagged == false )
                then
                    modify($t) { setFlagged(true) };
                end
                """);

        Trade after = new Trade("ACME", "NEW", 50_000);
        KieSession s2 = engine.getCurrent().newKieSession();
        try {
            s2.insert(after);
            s2.fireAllRules(100);
            assertTrue(after.isFlagged());
        } finally {
            s2.dispose();
        }
    }
}
