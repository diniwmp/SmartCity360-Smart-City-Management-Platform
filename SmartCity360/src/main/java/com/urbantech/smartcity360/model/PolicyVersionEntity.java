package com.urbantech.smartcity360.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "policy_versions")
@Getter @Setter @NoArgsConstructor
public class PolicyVersionEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private PolicyEntity policy;

    @Column(nullable = false) private Integer versionNo;
    @Column(nullable = false, columnDefinition = "TEXT") private String ruleText;
    @Column(length = 255) private String changeNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(nullable = false) private LocalDateTime changedAt = LocalDateTime.now();
}