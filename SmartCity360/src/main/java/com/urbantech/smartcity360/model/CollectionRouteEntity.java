package com.urbantech.smartcity360.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "collection_routes")
@Getter @Setter @NoArgsConstructor
public class CollectionRouteEntity extends BaseEntity {
    @Column(nullable = false, length = 80) private String routeName;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private DayOfWeek scheduledDay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_staff_id")
    private User assignedStaff;

    @ManyToMany
    @JoinTable(name = "route_bins",
            joinColumns = @JoinColumn(name = "route_id"),
            inverseJoinColumns = @JoinColumn(name = "bin_id"))
    @OrderColumn(name = "stop_order")
    private List<WasteBinEntity> bins = new ArrayList<>();

    @Column(nullable = false) private boolean completed = false;
}