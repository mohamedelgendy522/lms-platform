package com.example.lmsservice.assignment.service;

import com.example.lmsservice.assignment.entity.LatePolicy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class LatePolicyFactory {

    @Qualifier("fixedPenaltyStrategy")
    private final LateStrategy fixedPenaltyStrategy;
    @Qualifier("rejectLateStrategy")
    private final LateStrategy rejectLateStrategy;
    public LatePolicyFactory(
            @Qualifier("fixedPenaltyStrategy") LateStrategy fixedPenaltyStrategy,
            @Qualifier("rejectLateStrategy") LateStrategy rejectLateStrategy) {
        this.fixedPenaltyStrategy = fixedPenaltyStrategy;
        this.rejectLateStrategy = rejectLateStrategy;
    }

    public LateStrategy getLateStrategy(LatePolicy policy) {
        return switch (policy) {
            case FIXED_PENALTY -> fixedPenaltyStrategy;
            case REJECT_LATE -> rejectLateStrategy;
        };
    }
}