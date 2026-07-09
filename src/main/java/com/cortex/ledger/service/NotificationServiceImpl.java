package com.cortex.ledger.service;

import com.cortex.ledger.dao.NotificationDAO;
import com.cortex.ledger.model.Notification;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDAO notificationDAO;

    @Autowired
    public NotificationServiceImpl(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    @Override
    public Notification sendNotification(User user, String message) {
        Notification notif = Notification.builder()
                .user(user)
                .message(message)
                .isRead(false)
                .build();
        return notificationDAO.save(notif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getRecent(Long userId, int limit) {
        return notificationDAO.findByUserId(userId, limit);
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationDAO.markAllAsRead(userId);
    }
}
