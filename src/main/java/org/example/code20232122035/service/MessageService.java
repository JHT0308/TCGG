package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.Message;

import java.util.List;
import java.util.Map;

public interface MessageService extends IService<Message> {
    void sendMessage(Long senderId, Long receiverId, String content);
    List<Map<String, Object>> getConversation(Long userId1, Long userId2);
    List<Map<String, Object>> getConversationList(Long userId);
    int getUnreadCount(Long userId);
    void markAsRead(Long senderId, Long receiverId);
}
