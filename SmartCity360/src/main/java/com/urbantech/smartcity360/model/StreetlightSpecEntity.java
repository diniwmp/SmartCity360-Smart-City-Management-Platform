package com.urbantech.smartcity360.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "streetlight_specs")
@Getter @Setter @NoArgsConstructor
public class StreetlightSpecEntity extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String specCode;
    @Column(nullable = false, length = 80) private String modelName;
    @Column(nullable = false) private Integer wattage;
    @Column(nullable = false, length = 30) private String bulbType;
    private Integer colorTemperatureK;
    private Integer lifespanHours;
}