package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.Notification;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.NotificationMapper;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
    private final UserMapper userMapper;

    public NotificationServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void notify(Long userId, Long fromUserId, String type, Long targetId, String content) {
        if (userId.equals(fromUserId)) return;
        Notification n = new Notification();
        n.setUserId(userId);
        n.setFromUserId(fromUserId);
        n.setType(type);
        n.setTargetId(targetId);
        n.setContent(content);
        n.setIsRead(0);
        save(n);
    }

    @Override
    public List<Notification> getNotifications(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).orderByDesc(Notification::getCreateTime);
        List<Notification> list = list(wrapper);
        for (Notification n : list) {
            User fromUser = userMapper.selectById(n.getFromUserId());
            if (fromUser != null) {
                n.setFromNickname(fromUser.getNickname());
                n.setFromAvatar(fromUser.getAvatar());
            }
        }
        return list;
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0);
        return (int) count(wrapper);
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        Notification n = getById(id);
        if (n != null) {
            n.setIsRead(1);
            updateById(n);
        }
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0);
        List<Notification> unread = list(wrapper);
        for (Notification n : unread) {
            n.setIsRead(1);
            updateById(n);
        }
    }
}
