package com.example.demo.controller;




import com.example.demo.model.ConnectionStatus;
import com.example.demo.model.MessageDelivery;
import com.example.demo.model.UserConnection;
import com.example.demo.service.NetworkOptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/optimization")
@CrossOrigin(origins = "*")
public class NetworkOptimizationController {

    @Autowired
    private NetworkOptimizationService networkOptimizationService;

    @PostMapping("/connection/update")
    public ResponseEntity<Void> updateConnection(
            @RequestParam ConnectionStatus status,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) Integer port,
            @RequestParam(required = false) String userAgent,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            networkOptimizationService.updateUserConnection(userId, status, deviceId, ipAddress, port, userAgent);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/connection/status/{userId}")
    public ResponseEntity<Boolean> isUserOnline(@PathVariable String userId) {
        try {
            boolean isOnline = networkOptimizationService.isUserOnline(userId);
            return ResponseEntity.ok(isOnline);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }

    @PostMapping("/message/optimize")
    public ResponseEntity<Void> optimizeMessageDelivery(
            @RequestParam String messageId,
            @RequestParam String recipientId,
            @RequestParam String encryptedContent,
            Authentication authentication) {
        try {
            String senderId = authentication.getName();
            networkOptimizationService.optimizeMessageDelivery(messageId, senderId, recipientId, encryptedContent);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/message/delivered/{messageId}")
    public ResponseEntity<Void> markMessageDelivered(@PathVariable String messageId) {
        try {
            networkOptimizationService.markMessageDelivered(messageId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/message/failed/{messageId}")
    public ResponseEntity<Void> markMessageFailed(
            @PathVariable String messageId,
            @RequestParam String failureReason) {
        try {
            networkOptimizationService.markMessageFailed(messageId, failureReason);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users/online")
    public ResponseEntity<List<UserConnection>> getOnlineUsers() {
        try {
            List<UserConnection> onlineUsers = networkOptimizationService.getOnlineUsers();
            return ResponseEntity.ok(onlineUsers);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users/offline")
    public ResponseEntity<List<UserConnection>> getOfflineUsers() {
        try {
            List<UserConnection> offlineUsers = networkOptimizationService.getOfflineUsers();
            return ResponseEntity.ok(offlineUsers);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/deliveries/pending")
    public ResponseEntity<List<MessageDelivery>> getPendingDeliveries() {
        try {
            List<MessageDelivery> pendingDeliveries = networkOptimizationService.getPendingDeliveries();
            return ResponseEntity.ok(pendingDeliveries);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/retry")
    public ResponseEntity<Void> retryFailedDeliveries() {
        try {
            networkOptimizationService.retryFailedDeliveries();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

