package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.Notification;

import java.util.List;

public interface NotificationService extends IService<Notification> {
    void notify(Long userId, Long fromUserId, String type, Long targetId, String content);
    List<Notification> getNotifications(Long userId);
    int getUnreadCount(Long userId);
    void markAsRead(Long id);
    void markAllAsRead(Long userId);
}
