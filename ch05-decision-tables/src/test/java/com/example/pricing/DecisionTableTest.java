package com.example.pricing;

import com.example.pricing.model.Order;
import org.drools.decisiontable.InputType;
import org.drools.decisiontable.SpreadsheetCompiler;
import org.drools.model.codegen.ExecutableModelProject;
import org.drools.template.ObjectDataCompiler;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionTableTest {
    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();

    @Test
    void spreadsheetCompilerProducesValidDrl() {
        SpreadsheetCompiler compiler = new SpreadsheetCompiler();
        try (InputStream is = getClass().getResourceAsStream("/com/example/pricing/rates.drl.xlsx")) {
            String drl = compiler.compile(is, InputType.XLS);
            assertTrue(drl.contains("package com.example.pricing;"));
            assertTrue(drl.contains("Local light"));
            assertTrue(drl.contains("Fallback flat rate"));
        } catch (Exception e) {
            throw new AssertionError("Failed to compile rates.drl.xlsx", e);
        }
    }

    @Test
    void ontarioLightAndHeavyOrdersMatchExpectedRates() {
        assertRate("Ontario", 1.5, 9.50, "Local light");
        assertRate("Ontario", 12.0, 24.00, "Local heavy");
        assertRate("Canada", 1.0, 15.00, "National light");
        assertRate("International", 5.0, 49.00, "Fallback flat rate");
    }

    @Test
    void ruleTemplateGeneratesRunnableDrlFromData() {
        List<Map<String, Object>> rows = List.of(
                Map.of("destination", "Quebec", "maxWeight", 2, "rate", 11.25, "label", "QC light"),
                Map.of("destination", "Quebec", "maxWeight", 20, "rate", 27.50, "label", "QC heavy")
        );

        ObjectDataCompiler compiler = new ObjectDataCompiler();
        String drl;
        try (InputStream template = getClass().getResourceAsStream("/com/example/pricing/template/shipping-template.drt")) {
            drl = compiler.compile(rows, template);
        } catch (Exception e) {
            throw new AssertionError("Failed to compile template", e);
        }

        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();
        kfs.write("src/main/resources/com/example/pricing/template/generated.drl", drl);
        KieBuilder builder = ks.newKieBuilder(kfs).buildAll(ExecutableModelProject.class);
        assertFalse(builder.getResults().hasMessages(Message.Level.ERROR),
                () -> builder.getResults().toString());

        KieContainer kc = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
        KieSession session = kc.newKieSession();
        try {
            Order order = new Order("Quebec", 1.5);
            session.insert(order);
            session.fireAllRules(100);
            assertEquals(11.25, order.getRate(), 0.001);
            assertEquals("QC light", order.getRuleApplied());
        } finally {
            session.dispose();
        }
    }

    private void assertRate(String destination, double weightKg, double expectedRate, String expectedLabel) {
        KieSession s = CONTAINER.newKieSession("shippingSession");
        try {
            Order order = new Order(destination, weightKg);
            s.insert(order);
            int fired = s.fireAllRules(100);
            assertEquals(1, fired);
            assertEquals(expectedRate, order.getRate(), 0.001);
            assertEquals(expectedLabel, order.getRuleApplied());
        } finally {
            s.dispose();
        }
    }
}
