package com.cavedesvins.audit.entity;

import com.cavedesvins.audit.enums.AuditAction;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs",
        indexes = {
                @Index(name = "idx_al_user_id", columnList = "user_id"),
                @Index(name = "idx_al_server_ts", columnList = "server_timestamp"),
                @Index(name = "idx_al_op_uuid", columnList = "operation_uuid")
        })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operation_uuid", length = 36)
    private String operationUuid;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "device_id", length = 36)
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private AuditAction action;

    @Column(name = "entity_type", length = 100)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "client_timestamp")
    private LocalDateTime clientTimestamp;

    @CreatedDate
    @Column(name = "server_timestamp", nullable = false, updatable = false)
    private LocalDateTime serverTimestamp;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "correlation_id", length = 36)
    private String correlationId;
}
