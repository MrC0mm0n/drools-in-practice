package com.example.security.model;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;

@Role(Role.Type.EVENT)
@Expires("1h")
public class PaymentConfirmed {
    private String orderId;

    public PaymentConfirmed() {
    }

    public PaymentConfirmed(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
