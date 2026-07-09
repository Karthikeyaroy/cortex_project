package com.cortex.ledger.dao;

import com.cortex.ledger.model.Notification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class NotificationDAOImpl implements NotificationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Notification> findByUserId(Long userId, int limit) {
        return entityManager.createQuery(
                "SELECT n FROM Notification n WHERE n.user.id = :userId ORDER BY n.createdAt DESC",
                Notification.class)
                .setParameter("userId", userId)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public void markAllAsRead(Long userId) {
        entityManager.createQuery(
                "UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public Notification save(Notification notification) {
        if (notification.getId() == null) {
            entityManager.persist(notification);
            return notification;
        } else {
            return entityManager.merge(notification);
        }
    }
}
