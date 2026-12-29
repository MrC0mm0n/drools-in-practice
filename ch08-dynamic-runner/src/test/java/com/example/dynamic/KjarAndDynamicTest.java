package com.example.dynamic;

import com.example.kjar.model.Cart;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KjarAndDynamicTest {

    @Test
    void loadsCompiledKjarFromClasspath() {
        KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
        KieSession session = container.newKieSession("pricingSession");
        try {
            Cart cart = new Cart("GOLD", 250.0);
            session.insert(cart);
            session.fireAllRules(100);
            assertEquals(0.15, cart.getDiscountRate(), 0.001);
        } finally {
            session.dispose();
        }
    }

    @Test
    void compilesValidDrlDynamicallyWithKieFileSystem() {
        String drl = """
                package com.example.dynamic;
                import com.example.kjar.model.Cart;

                rule "Platinum discount"
                when
                    $c : Cart( tier == "PLATINUM", discountRate == 0.0 )
                then
                    modify($c) { setDiscountRate(0.25) };
                end
                """;
        KieContainer container = DynamicRuleCompiler.compileFromDrl(
                "src/main/resources/com/example/dynamic/rules.drl", drl);
        KieSession session = container.newKieSession();
        try {
            Cart cart = new Cart("PLATINUM", 500.0);
            session.insert(cart);
            session.fireAllRules(100);
            assertEquals(0.25, cart.getDiscountRate(), 0.001);
        } finally {
            session.dispose();
        }
    }

    @Test
    void rejectsInvalidDrlAtCompilationTime() {
        String brokenDrl = """
                package com.example.dynamic;
                rule "Broken"
                when
                    NonExistentType( foo == )
                then
                end
                """;
        assertThrows(IllegalStateException.class, () ->
                DynamicRuleCompiler.compileFromDrl("src/main/resources/com/example/dynamic/broken.drl", brokenDrl));
    }
}
