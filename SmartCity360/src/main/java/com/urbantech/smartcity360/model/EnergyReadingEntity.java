
package com.urbantech.smartcity360.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "energy_readings")
@Getter @Setter @NoArgsConstructor
public class EnergyReadingEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meter_id", nullable = false)
    private EnergyMeterEntity meter;

    @Column(nullable = false) private Double kwhValue;
    private Double voltage;
    @Column(nullable = false) private LocalDateTime readingTime = LocalDateTime.now();
    @Column(length = 100) private String layersApplied;
    @Column(columnDefinition = "TEXT") private String securedPayload;
}