package com.cortex.ledger.dao;

import com.cortex.ledger.model.Notification;
import java.util.List;

public interface NotificationDAO {
    List<Notification> findByUserId(Long userId, int limit);
    void markAllAsRead(Long userId);
    Notification save(Notification notification);
}
