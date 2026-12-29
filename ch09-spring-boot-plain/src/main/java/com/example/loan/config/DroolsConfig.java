package com.example.loan.config;

import org.drools.model.codegen.ExecutableModelProject;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieRuntimeFactory;
import org.kie.dmn.api.core.DMNRuntime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;

@Configuration
public class DroolsConfig {
    private static final String RULES_PATTERN = "classpath*:rules/**/*.{drl,xlsx,dmn}";

    @Bean
    public KieContainer kieContainer() throws IOException {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        Resource[] resources = new PathMatchingResourcePatternResolver().getResources(RULES_PATTERN);
        for (Resource r : resources) {
            kfs.write("src/main/resources/rules/" + r.getFilename(),
                    ks.getResources().newByteArrayResource(r.getContentAsByteArray()));
        }

        KieBuilder builder = ks.newKieBuilder(kfs).buildAll(ExecutableModelProject.class);
        Results results = builder.getResults();
        if (results.hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException("Rule compilation failed: " + results.getMessages());
        }
        return ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
    }

    @Bean
    public KieBase kieBase(KieContainer container) {
        return container.getKieBase();
    }

    @Bean
    public DMNRuntime dmnRuntime(KieBase kieBase) {
        return KieRuntimeFactory.of(kieBase).get(DMNRuntime.class);
    }
}
