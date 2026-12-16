package com.example.investment.domain.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

@Service
public class ApprovalPolicy {

    public int getRequiredApprovers(BigDecimal amount) {
        return amount.divide(
            BigDecimal.valueOf(1000),
            0,
            RoundingMode.CEILING
        ).intValueExact();
    }

}
