package com.example.pricing;

import com.example.pricing.model.Address;
import com.example.pricing.model.Alert;
import com.example.pricing.model.Customer;
import com.example.pricing.model.Item;
import com.example.pricing.model.Order;
import com.example.pricing.model.Shipment;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.FactHandle;
import org.kie.api.runtime.rule.QueryResults;
import org.kie.api.runtime.rule.QueryResultsRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PricingRulesTest {
    private static final Logger LOG = LoggerFactory.getLogger(PricingRulesTest.class);
    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();

    @Test
    void largeOrderDiscountAndQueryWithoutLooping() {
        KieSession s = CONTAINER.newKieSession("pricingSession");
        try {
            s.setGlobal("log", LOG);
            Order order = new Order("O-1", "C-1", 1200.00, "NEW", 11, LocalDate.of(2026, 11, 2));
            s.insert(order);

            int fired = s.fireAllRules(100);
            assertEquals(1, fired);
            assertEquals(1080.00, order.getTotal(), 0.001);
            assertTrue(order.isDiscounted());

            QueryResults largeOrders = s.getQueryResults("large orders", 1000.0);
            assertEquals(1, largeOrders.size());
            QueryResultsRow row = largeOrders.iterator().next();
            assertEquals("O-1", ((Order) row.get("$o")).getId());

            QueryResults discounts = s.getQueryResults("discounts for order", "O-1");
            assertEquals(1, discounts.size());
        } finally {
            s.dispose();
        }
    }

    @Test
    void weekendOntarioOrderGetsFreeShippingAndAccumulateFlagsHighSpender() {
        KieSession s = CONTAINER.newKieSession("pricingSession");
        try {
            s.setGlobal("log", LOG);
            Customer c = new Customer("C-2", "GOLD", "ana@example.com", new Address("Toronto", "ON"));
            Order o1 = new Order("O-10", "C-2", 3000.00, "NEW", 12, LocalDate.of(2026, 12, 5)); // Saturday (2700 after 10% off)
            Order o2 = new Order("O-11", "C-2", 3000.00, "HELD", 12, LocalDate.of(2026, 12, 6)); // Sunday (2700 after 10% off)

            s.insert(c);
            s.insert(o1);
            s.insert(o2);
            s.fireAllRules(100);

            assertTrue(o1.isShippingFree());
            assertTrue(o2.isShippingFree());
            assertTrue(c.isHighSpender());
        } finally {
            s.dispose();
        }
    }

    @Test
    void truthMaintenanceRetractsVipBadgeWhenTierChanges() {
        KieSession s = CONTAINER.newKieSession("pricingSession");
        try {
            s.setGlobal("log", LOG);
            Customer c = new Customer("C-3", "VIP", "vip@example.com", null);
            FactHandle fh = s.insert(c);
            s.fireAllRules(100);
            assertEquals(1, s.getQueryResults("vip badges", "C-3").size());

            c.setTier("STANDARD");
            s.update(fh, c);
            s.fireAllRules(100);
            assertEquals(0, s.getQueryResults("vip badges", "C-3").size());
        } finally {
            s.dispose();
        }
    }

    @Test
    void fromExistsNotAndForallWorkTogether() {
        KieSession s = CONTAINER.newKieSession("pricingSession");
        try {
            s.setGlobal("log", LOG);
            Order o = new Order("O-20", "C-4", 80.00, "NEW", 5, LocalDate.of(2026, 5, 11));
            Item i1 = new Item("I-1", "GLASS-VASE", 40.0, true);
            Item i2 = new Item("I-2", "BOOK", 40.0, false);
            o.setItems(List.of(i1, i2));

            s.insert(o);
            s.insert(i1);
            s.insert(i2);
            s.insert(new Shipment("I-1"));
            s.insert(new Shipment("I-2"));
            s.insert(new Alert("HIGH", "Gateway latency spike"));
            s.fireAllRules(100);

            long allShipped = s.getObjects(obj -> obj.getClass().getSimpleName().equals("AllItemsShipped")).size();
            assertEquals(1, allShipped);

            List<Alert> alerts = s.getObjects(Alert.class::isInstance).stream()
                    .map(Alert.class::cast)
                    .toList();
            assertTrue(alerts.stream().anyMatch(a -> a.getMessage().contains("GLASS-VASE")));
            assertTrue(alerts.stream().anyMatch(a -> a.getMessage().contains("Unpaid order during high alert: O-20")));
        } finally {
            s.dispose();
        }
    }

    @Test
    void universityEmailRegexMatchesDiscount() {
        KieSession s = CONTAINER.newKieSession("pricingSession");
        try {
            s.setGlobal("log", LOG);
            Customer c = new Customer("C-5", "STD", "student@utoronto.ca", new Address("Toronto", "ON"));
            Order o = new Order("O-30", "C-5", 100.00, "NEW", 9, LocalDate.of(2026, 9, 1));
            s.insert(c);
            s.insert(o);
            s.fireAllRules(100);
            assertEquals(95.00, o.getTotal(), 0.001);
            assertTrue(o.isDiscounted());
        } finally {
            s.dispose();
        }
    }

    @Test
    void agendaGroupsFireInStackOrderAndActivationGroupExcludesLowerSalience() {
        KieSession s = CONTAINER.newKieSession("phasesSession");
        try {
            List<String> log = new ArrayList<>();
            s.setGlobal("executionLog", log);
            s.insert(new Order("O-40", "C-6", 800.00, "NEW", 3, LocalDate.of(2026, 3, 2)));

            // Agenda groups form a stack: last focused fires first.
            s.getAgenda().getAgendaGroup("decision").setFocus();
            s.getAgenda().getAgendaGroup("calculation").setFocus();
            s.getAgenda().getAgendaGroup("validation").setFocus();
            s.fireAllRules(100);

            assertEquals(List.of("validation:O-40", "calc-high:O-40", "decision:O-40"), log);
        } finally {
            s.dispose();
        }
    }

    @Test
    void dslRuleCompilesAndExecutes() {
        KieSession s = CONTAINER.newKieSession("dslSession");
        try {
            Customer vip = new Customer("C-7", "VIP", "prof@utoronto.ca", null);
            Customer other = new Customer("C-8", "VIP", "other@example.com", null);
            s.insert(vip);
            s.insert(other);
            s.fireAllRules(100);

            assertTrue(vip.isHighSpender());
            assertFalse(other.isHighSpender());
        } finally {
            s.dispose();
        }
    }
}
