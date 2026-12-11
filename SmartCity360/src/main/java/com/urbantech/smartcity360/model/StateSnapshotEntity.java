package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.SnapshotType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "state_snapshots")
@Getter @Setter @NoArgsConstructor
public class StateSnapshotEntity extends BaseEntity {
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private SnapshotType snapshotType;
    @Column(nullable = false) private Long targetId;
    @Column(nullable = false, columnDefinition = "TEXT") private String stateData;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false) private boolean restored = false;
}