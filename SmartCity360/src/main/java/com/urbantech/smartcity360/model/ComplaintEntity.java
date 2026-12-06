package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.ComplaintCategory;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
@Getter @Setter @NoArgsConstructor
public class ComplaintEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String referenceNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "citizen_id", nullable = false)
    private User citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private ZoneEntity zone;

    @Column(nullable = false, length = 150) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ComplaintCategory category;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private SeverityLevel severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private EscalationStatus status = EscalationStatus.SUBMITTED;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private EscalationLevel currentLevel = EscalationLevel.LOCAL_STAFF;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}