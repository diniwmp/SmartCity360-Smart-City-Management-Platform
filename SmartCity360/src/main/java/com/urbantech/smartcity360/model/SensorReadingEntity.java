package com.urbantech.smartcity360.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings")
@Getter @Setter @NoArgsConstructor
public class SensorReadingEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private SensorEntity sensor;

    @Column(nullable = false) private Double readingValue;
    @Column(nullable = false) private LocalDateTime readingTime = LocalDateTime.now();
}