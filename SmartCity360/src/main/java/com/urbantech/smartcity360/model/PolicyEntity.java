package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.PolicyCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "city_policies")
@Getter @Setter @NoArgsConstructor
public class PolicyEntity extends BaseEntity {
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private PolicyCategory category;
    @Column(nullable = false, columnDefinition = "TEXT") private String ruleText;   // DSL
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false) private Integer currentVersion = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
}