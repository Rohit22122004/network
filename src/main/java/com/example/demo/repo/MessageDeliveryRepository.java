package com.example.demo.repo;




import com.example.demo.model.DeliveryStatus;
import com.example.demo.model.MessageDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MessageDeliveryRepository extends JpaRepository<MessageDelivery, Long> {

    Optional<MessageDelivery> findByMessageId(String messageId);

    List<MessageDelivery> findByRecipientIdAndStatus(String recipientId, DeliveryStatus status);

    List<MessageDelivery> findByStatusAndNextRetryAtBefore(DeliveryStatus status, LocalDateTime nextRetryAt);

    @Query("SELECT md FROM MessageDelivery md WHERE md.status = 'PENDING' AND md.retryCount < :maxRetries")
    List<MessageDelivery> findPendingDeliveries(@Param("maxRetries") Integer maxRetries);

    @Query("SELECT md FROM MessageDelivery md WHERE md.status = 'RETRYING' AND md.nextRetryAt <= :now")
    List<MessageDelivery> findRetryableDeliveries(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(md) FROM MessageDelivery md WHERE md.status = 'DELIVERED' AND md.deliveredAt >= :since")
    long countDeliveredMessages(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(md) FROM MessageDelivery md WHERE md.status = 'FAILED' AND md.createdAt >= :since")
    long countFailedMessages(@Param("since") LocalDateTime since);
}
