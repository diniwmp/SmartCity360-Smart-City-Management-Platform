
package com.urbantech.smartcity360.model;

import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.DeliveryStatus;
import com.urbantech.smartcity360.model.enums.NotificationChannel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor
public class NotificationEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id")
    private User recipient;

    @Column(nullable = false, length = 150) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 15) private AlertType alertType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private SeverityLevel severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private NotificationChannel channel;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private DeliveryStatus deliveryStatus = DeliveryStatus.SENT;

    @Column(name = "is_read", nullable = false) private boolean read = false;
    @Column(length = 60) private String sourceRef;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
}