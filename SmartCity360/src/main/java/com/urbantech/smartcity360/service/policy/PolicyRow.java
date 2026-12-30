package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.model.PolicyEntity;
import com.urbantech.smartcity360.model.enums.PolicyCategory;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PolicyRow {
    private final Long id;
    private final String name;
    private final PolicyCategory category;
    private final String ruleText;
    private final boolean active;
    private final int version;
    private final String updatedLabel;

    public static PolicyRow of(PolicyEntity policy) {
        LocalDateTime changed = policy.getUpdatedAt() != null ? policy.getUpdatedAt() : policy.getCreatedAt();
        return new PolicyRow(policy.getId(), policy.getName(), policy.getCategory(), policy.getRuleText(),
                policy.isActive(), policy.getCurrentVersion(), DateFormats.dateTime(changed));
    }
}