package com.freemenu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scan_events")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ScanEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    private String userAgent;

    private String language; // 瀏覽器語言

    private String ipAddress;

    private String referer;

    private String deviceType; // MOBILE, DESKTOP, TABLET

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime scannedAt;
}
