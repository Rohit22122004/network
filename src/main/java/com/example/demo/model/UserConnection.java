package com.example.demo.model;



import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_connections")
@EntityListeners(AuditingEntityListener.class)
public class UserConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ConnectionStatus status = ConnectionStatus.OFFLINE;

    @Column
    private String deviceId;

    @Column
    private String ipAddress;

    @Column
    private Integer port;

    @Column
    private String userAgent;

    @Column
    private LocalDateTime lastSeen;

    @Column
    private Integer bandwidth; // in kbps

    @Column
    private Double signalStrength; // -100 to 0 dBm

    @Column
    private String networkType; // WiFi, 4G, 5G, Satellite

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Constructors
    public UserConnection() {}

    public UserConnection(String userId, ConnectionStatus status) {
        this.userId = userId;
        this.status = status;
        this.lastSeen = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public ConnectionStatus getStatus() { return status; }
    public void setStatus(ConnectionStatus status) { this.status = status; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public LocalDateTime getLastSeen() { return lastSeen; }
    public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }

    public Integer getBandwidth() { return bandwidth; }
    public void setBandwidth(Integer bandwidth) { this.bandwidth = bandwidth; }

    public Double getSignalStrength() { return signalStrength; }
    public void setSignalStrength(Double signalStrength) { this.signalStrength = signalStrength; }

    public String getNetworkType() { return networkType; }
    public void setNetworkType(String networkType) { this.networkType = networkType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
