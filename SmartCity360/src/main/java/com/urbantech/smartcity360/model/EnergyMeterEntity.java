
package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.OperationalStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "energy_meters")
@Getter @Setter @NoArgsConstructor
public class EnergyMeterEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String meterCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", nullable = false)
    private ZoneEntity zone;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private OperationalStatus status = OperationalStatus.ACTIVE;
    private LocalDate installedDate;
}