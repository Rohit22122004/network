package com.example.demo.repo;




import com.example.demo.model.ConnectionStatus;
import com.example.demo.model.UserConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserConnectionRepository extends JpaRepository<UserConnection, Long> {

    Optional<UserConnection> findByUserId(String userId);

    List<UserConnection> findByStatus(ConnectionStatus status);

    @Query("SELECT uc FROM UserConnection uc WHERE uc.status = 'ONLINE' AND uc.lastSeen > :threshold")
    List<UserConnection> findActiveConnections(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT uc FROM UserConnection uc WHERE uc.status = 'OFFLINE' AND uc.lastSeen < :threshold")
    List<UserConnection> findInactiveConnections(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT COUNT(uc) FROM UserConnection uc WHERE uc.status = 'ONLINE'")
    long countOnlineUsers();

    @Query("SELECT uc FROM UserConnection uc WHERE uc.bandwidth < :bandwidth AND uc.status = 'ONLINE'")
    List<UserConnection> findLowBandwidthUsers(@Param("bandwidth") Integer bandwidth);
}
