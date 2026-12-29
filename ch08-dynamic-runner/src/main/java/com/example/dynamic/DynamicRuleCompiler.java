package com.example.dynamic;

import org.drools.model.codegen.ExecutableModelProject;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieContainer;

public final class DynamicRuleCompiler {
    private DynamicRuleCompiler() {
    }

    public static KieContainer compileFromDrl(String drlPath, String drlText) {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();
        ReleaseId releaseId = ks.newReleaseId("com.example.dynamic", "runtime-rules", "1.0.0-" + System.nanoTime());
        kfs.generateAndWritePomXML(releaseId);
        kfs.write(drlPath, drlText);

        KieBuilder builder = ks.newKieBuilder(kfs).buildAll(ExecutableModelProject.class);
        if (builder.getResults().hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException(builder.getResults().toString());
        }
        return ks.newKieContainer(releaseId);
    }

    public static KieBase compileKieBase(String drlPath, String drlText) {
        return compileFromDrl(drlPath, drlText).getKieBase();
    }
}
