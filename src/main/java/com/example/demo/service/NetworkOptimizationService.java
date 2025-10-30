package com.example.demo.service;

import com.example.demo.model.ConnectionStatus;
import com.example.demo.model.UserConnection;
import com.example.demo.model.MessageDelivery;
import com.example.demo.model.DeliveryStatus;
import com.example.demo.repo.MessageDeliveryRepository;
import com.example.demo.repo.UserConnectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Service
@Transactional
public class NetworkOptimizationService {

    @Autowired
    private UserConnectionRepository userConnectionRepository;

    @Autowired
    private MessageDeliveryRepository messageDeliveryRepository;

    @Value("${optimization.retry.max-attempts}")
    private Integer maxRetryAttempts;

    @Value("${optimization.retry.backoff-delay}")
    private Long backoffDelay;

    @Value("${optimization.compression.enabled}")
    private Boolean compressionEnabled;

    @Value("${optimization.compression.threshold}")
    private Long compressionThreshold;

    public void updateUserConnection(String userId, ConnectionStatus status, String deviceId,
                                     String ipAddress, Integer port, String userAgent) {
        Optional<UserConnection> existingConnection = userConnectionRepository.findByUserId(userId);

        UserConnection connection;
        if (existingConnection.isPresent()) {
            connection = existingConnection.get();
        } else {
            connection = new UserConnection();
            connection.setUserId(userId);
        }

        connection.setStatus(status);
        connection.setDeviceId(deviceId);
        connection.setIpAddress(ipAddress);
        connection.setPort(port);
        connection.setUserAgent(userAgent);
        connection.setLastSeen(LocalDateTime.now());

        userConnectionRepository.save(connection);
    }

    public boolean isUserOnline(String userId) {
        Optional<UserConnection> connection = userConnectionRepository.findByUserId(userId);
        return connection.isPresent() && connection.get().getStatus() == ConnectionStatus.ONLINE;
    }

    public void optimizeMessageDelivery(String messageId, String senderId, String recipientId,
                                        String encryptedContent) {
        boolean recipientOnline = isUserOnline(recipientId);

        MessageDelivery delivery = new MessageDelivery(messageId, senderId, recipientId);
        delivery.setStatus(DeliveryStatus.PENDING);

        String optimizedContent = encryptedContent;
        if (compressionEnabled && encryptedContent.getBytes().length > compressionThreshold) {
            optimizedContent = compressContent(encryptedContent);
            delivery.setCompressed(true);
            delivery.setOriginalSize((long) encryptedContent.getBytes().length);
            delivery.setCompressedSize((long) optimizedContent.getBytes().length);
            delivery.setCompressionRatio(String.format("%.2f%%",
                    (1.0 - (double) optimizedContent.getBytes().length / encryptedContent.getBytes().length) * 100));
        }

        delivery.setContent(optimizedContent);
        messageDeliveryRepository.save(delivery);

        if (!recipientOnline) {
            delivery.setNextRetryAt(LocalDateTime.now().plusSeconds(30));
            messageDeliveryRepository.save(delivery);
        }
    }

    public void retryFailedDeliveries() {
        List<MessageDelivery> retryableDeliveries = messageDeliveryRepository
                .findRetryableDeliveries(LocalDateTime.now());

        for (MessageDelivery delivery : retryableDeliveries) {
            if (delivery.getRetryCount() < maxRetryAttempts) {
                delivery.setRetryCount(delivery.getRetryCount() + 1);
                delivery.setStatus(DeliveryStatus.RETRYING);
                delivery.setNextRetryAt(LocalDateTime.now().plusSeconds(
                        backoffDelay * (long) Math.pow(2, delivery.getRetryCount())));

                messageDeliveryRepository.save(delivery);
            } else {
                delivery.setStatus(DeliveryStatus.FAILED);
                delivery.setFailureReason("Max retry attempts exceeded");
                messageDeliveryRepository.save(delivery);
            }
        }
    }

    public void markMessageDelivered(String messageId) {
        Optional<MessageDelivery> delivery = messageDeliveryRepository.findByMessageId(messageId);
        delivery.ifPresent(d -> {
            d.setStatus(DeliveryStatus.DELIVERED);
            d.setDeliveredAt(LocalDateTime.now());
            messageDeliveryRepository.save(d);
        });
    }

    public void markMessageFailed(String messageId, String failureReason) {
        Optional<MessageDelivery> delivery = messageDeliveryRepository.findByMessageId(messageId);
        delivery.ifPresent(d -> {
            d.setStatus(DeliveryStatus.FAILED);
            d.setFailureReason(failureReason);
            messageDeliveryRepository.save(d);
        });
    }

    public List<UserConnection> getOnlineUsers() {
        return userConnectionRepository.findByStatus(ConnectionStatus.ONLINE);
    }

    public List<UserConnection> getOfflineUsers() {
        return userConnectionRepository.findByStatus(ConnectionStatus.OFFLINE);
    }

    public List<MessageDelivery> getPendingDeliveries() {
        return messageDeliveryRepository.findPendingDeliveries(maxRetryAttempts);
    }

    private String compressContent(String content) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
                gzipOut.write(content.getBytes());
            }
            return java.util.Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to compress content", e);
        }
    }

    private String decompressContent(String compressedContent) {
        try {
            byte[] decoded = java.util.Base64.getDecoder().decode(compressedContent);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPInputStream gzipIn = new GZIPInputStream(new java.io.ByteArrayInputStream(decoded))) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = gzipIn.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
            }
            return baos.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to decompress content", e);
        }
    }
}
