package com.cortex.ledger.service;

import com.cortex.ledger.model.Notification;
import com.cortex.ledger.model.User;
import java.util.List;

public interface NotificationService {
    Notification sendNotification(User user, String message);
    List<Notification> getRecent(Long userId, int limit);
    void markAllAsRead(Long userId);
}
