
package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.PowerStatus;
import com.urbantech.smartcity360.model.enums.ZoneType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "zones")
@Getter @Setter @NoArgsConstructor
public class ZoneEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, length = 100) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ZoneType zoneType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ZoneEntity parent;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private PowerStatus powerStatus = PowerStatus.ON;
    private Double ratedLoadKw;
    @Column(precision = 12, scale = 2) private BigDecimal maintenanceCost;
    private Double latitude;
    private Double longitude;
}