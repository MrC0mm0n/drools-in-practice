package com.example.security.model;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("occurredAt")
@Expires("30m")
public class LoginAttempt {
    private String userId;
    private boolean success;
    private long occurredAt;

    public LoginAttempt() {
    }

    public LoginAttempt(String userId, boolean success, long occurredAt) {
        this.userId = userId;
        this.success = success;
        this.occurredAt = occurredAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public long getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(long occurredAt) {
        this.occurredAt = occurredAt;
    }
}
