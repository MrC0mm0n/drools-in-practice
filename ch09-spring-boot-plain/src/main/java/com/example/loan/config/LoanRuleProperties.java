package com.example.loan.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "loan.rules")
public record LoanRuleProperties(int maxAmount, int maxRuleFirings) {
}
