package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.BinStatus;
import com.urbantech.smartcity360.model.enums.BinType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "waste_bins")
@Getter @Setter @NoArgsConstructor
public class WasteBinEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String binCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private ZoneEntity zone;

    @Column(length = 50) private String templateName;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private BinType binType;
    @Column(nullable = false) private Integer capacityLitres;
    @Column(nullable = false) private Integer fillLevelPercent = 0;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private BinStatus status = BinStatus.NORMAL;
    private Double latitude;
    private Double longitude;
    private LocalDateTime lastCollectedAt;
}