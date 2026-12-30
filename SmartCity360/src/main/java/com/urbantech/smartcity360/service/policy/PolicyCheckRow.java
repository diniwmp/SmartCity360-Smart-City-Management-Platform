package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.model.PolicyEntity;
import com.urbantech.smartcity360.model.enums.PolicyCategory;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PolicyCheckRow {
    private final String policyName;
    private final PolicyCategory category;
    private final boolean triggered;
    private final String problem;

    public static PolicyCheckRow of(PolicyEntity policy, boolean triggered) {
        return new PolicyCheckRow(policy.getName(), policy.getCategory(), triggered, "");
    }

    public static PolicyCheckRow failed(PolicyEntity policy, String problem) {
        return new PolicyCheckRow(policy.getName(), policy.getCategory(), false, problem);
    }

    public boolean isFailed() {
        return !problem.isEmpty();
    }
}