package com.example.perf;

import org.drools.model.codegen.ExecutableModelProject;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieContainer;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Pattern from Chapters 9 & 10: compile a new KieBase off the request thread
 * and atomically swap it so in-flight requests finish on the previous version.
 */
public class HotSwappableRuleEngine {
    private final AtomicReference<KieBase> current;

    public HotSwappableRuleEngine(KieBase initial) {
        this.current = new AtomicReference<>(initial);
    }

    public KieBase getCurrent() {
        return current.get();
    }

    public void reloadFromDrl(String drlPath, String drlText) {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();
        ReleaseId releaseId = ks.newReleaseId("com.example.perf", "hotswap", "1.0." + System.nanoTime());
        kfs.generateAndWritePomXML(releaseId);
        kfs.write(drlPath, drlText);

        KieBuilder builder = ks.newKieBuilder(kfs).buildAll(ExecutableModelProject.class);
        if (builder.getResults().hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException(builder.getResults().toString());
        }
        KieContainer next = ks.newKieContainer(releaseId);
        current.set(next.getKieBase());
    }
}
