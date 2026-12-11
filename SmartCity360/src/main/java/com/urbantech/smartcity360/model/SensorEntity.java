
package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.OperationalStatus;
import com.urbantech.smartcity360.model.enums.SensorProtocol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "sensors")
@Getter @Setter @NoArgsConstructor
public class SensorEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String sensorCode;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private SensorType sensorType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private SensorProtocol protocol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private ZoneEntity zone;

    @Column(length = 15) private String unit;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private OperationalStatus status = OperationalStatus.ACTIVE;
    private LocalDate installedDate;
}