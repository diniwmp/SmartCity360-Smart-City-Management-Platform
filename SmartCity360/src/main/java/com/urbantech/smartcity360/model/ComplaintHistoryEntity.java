package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.HistoryEvent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_history")
@Getter @Setter @NoArgsConstructor
public class ComplaintHistoryEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private ComplaintEntity complaint;

    @Enumerated(EnumType.STRING) @Column(length = 20) private HistoryEvent eventType;
    @Enumerated(EnumType.STRING) @Column(length = 15) private EscalationLevel fromLevel;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private EscalationLevel toLevel;
    @Column(length = 255) private String actionNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private User handledBy;

    @Column(nullable = false) private LocalDateTime actionTime = LocalDateTime.now();
}