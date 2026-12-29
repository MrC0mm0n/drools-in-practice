package com.example.security;

import com.example.security.model.Alarm;
import com.example.security.model.Escalation;
import com.example.security.model.LoginAttempt;
import com.example.security.model.OrderPlaced;
import com.example.security.model.PaymentConfirmed;
import com.example.security.model.Reading;
import com.example.security.model.Sensor;
import com.example.security.model.User;
import org.drools.core.time.SessionPseudoClock;
import org.junit.jupiter.api.Test;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.KieSessionConfiguration;
import org.kie.api.runtime.conf.ClockTypeOption;
import org.kie.api.runtime.rule.EntryPoint;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityCepTest {
    private static final KieContainer CONTAINER =
            KieServices.Factory.get().getKieClasspathContainer();

    private KieSession newPseudoClockSession() {
        KieBase kb = CONTAINER.getKieBase("securityKBase");
        KieSessionConfiguration conf = KieServices.Factory.get().newKieSessionConfiguration();
        conf.setOption(ClockTypeOption.PSEUDO);
        return kb.newKieSession(conf, null);
    }

    @Test
    void locksUserAfterThreeFailedLoginsWithinFiveMinutes() {
        KieSession s = newPseudoClockSession();
        try {
            SessionPseudoClock clock = s.getSessionClock();
            EntryPoint logins = s.getEntryPoint("logins");
            User user = new User("u1", false);
            s.insert(user);

            long t0 = clock.getCurrentTime();
            logins.insert(new LoginAttempt("u1", false, t0));
            clock.advanceTime(2, TimeUnit.MINUTES);
            logins.insert(new LoginAttempt("u1", false, clock.getCurrentTime()));
            clock.advanceTime(2, TimeUnit.MINUTES);
            logins.insert(new LoginAttempt("u1", false, clock.getCurrentTime()));

            s.fireAllRules(100);
            assertTrue(user.isLocked());
        } finally {
            s.dispose();
        }
    }

    @Test
    void doesNotLockUserWhenAttemptsFallOutsideWindow() {
        KieSession s = newPseudoClockSession();
        try {
            SessionPseudoClock clock = s.getSessionClock();
            EntryPoint logins = s.getEntryPoint("logins");
            User user = new User("u2", false);
            s.insert(user);

            logins.insert(new LoginAttempt("u2", false, clock.getCurrentTime()));
            clock.advanceTime(6, TimeUnit.MINUTES);
            logins.insert(new LoginAttempt("u2", false, clock.getCurrentTime()));
            clock.advanceTime(1, TimeUnit.MINUTES);
            logins.insert(new LoginAttempt("u2", false, clock.getCurrentTime()));

            s.fireAllRules(100);
            assertFalse(user.isLocked());
        } finally {
            s.dispose();
        }
    }

    @Test
    void raisesAlarmWhenAverageOfLastTenReadingsExceedsThreshold() {
        KieSession s = newPseudoClockSession();
        try {
            s.insert(new Sensor("S1"));
            for (int i = 0; i < 10; i++) {
                s.insert(new Reading("S1", 85.0));
            }
            s.fireAllRules(100);

            Collection<?> alarms = s.getObjects(Alarm.class::isInstance);
            assertEquals(1, alarms.size());
        } finally {
            s.dispose();
        }
    }

    @Test
    void escalatesUnpaidOrderAfterTenMinutesButNotPaidOrder() {
        KieSession s = newPseudoClockSession();
        try {
            SessionPseudoClock clock = s.getSessionClock();
            s.insert(new OrderPlaced("A1"));
            s.insert(new OrderPlaced("A2"));

            clock.advanceTime(5, TimeUnit.MINUTES);
            s.insert(new PaymentConfirmed("A2"));
            s.fireAllRules(100);
            assertTrue(s.getObjects(Escalation.class::isInstance).isEmpty());

            clock.advanceTime(6, TimeUnit.MINUTES);
            s.fireAllRules(100);

            Collection<?> escalations = s.getObjects(Escalation.class::isInstance);
            assertEquals(1, escalations.size());
            assertEquals("A1", ((Escalation) escalations.iterator().next()).getOrderId());
        } finally {
            s.dispose();
        }
    }
}
