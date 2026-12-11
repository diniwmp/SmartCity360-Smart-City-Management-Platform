package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.DeviceStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "streetlights")
@Getter @Setter @NoArgsConstructor
public class StreetlightEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "spec_id", nullable = false)
    private StreetlightSpecEntity spec;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private ZoneEntity zone;

    @Column(nullable = false) private Double latitude;
    @Column(nullable = false) private Double longitude;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private DeviceStatus status = DeviceStatus.ON;
    @Column(nullable = false) private Integer brightnessPercent = 100;
    private LocalDate installedDate;
}