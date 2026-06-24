package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.Message;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.MessageMapper;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {
    private final UserMapper userMapper;

    public MessageServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void sendMessage(Long senderId, Long receiverId, String content) {
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("不能给自己发私信");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }
        Message msg = new Message();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setContent(content.trim());
        msg.setIsRead(0);
        save(msg);
    }

    @Override
    public List<Map<String, Object>> getConversation(Long userId1, Long userId2) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.and(inner -> inner.eq(Message::getSenderId, userId1).eq(Message::getReceiverId, userId2))
                .or(inner -> inner.eq(Message::getSenderId, userId2).eq(Message::getReceiverId, userId1)));
        wrapper.orderByAsc(Message::getCreateTime);
        List<Message> messages = list(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Message msg : messages) {
            User sender = userMapper.selectById(msg.getSenderId());
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("senderId", msg.getSenderId());
            map.put("receiverId", msg.getReceiverId());
            map.put("content", msg.getContent());
            map.put("createTime", msg.getCreateTime());
            map.put("senderNickname", sender != null ? sender.getNickname() : "未知");
            map.put("senderAvatar", sender != null ? sender.getAvatar() : "");
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getConversationList(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getSenderId, userId).or().eq(Message::getReceiverId, userId));
        wrapper.orderByDesc(Message::getCreateTime);
        List<Message> messages = list(wrapper);

        Map<Long, Message> latestMessages = new LinkedHashMap<>();
        for (Message msg : messages) {
            Long otherId = msg.getSenderId().equals(userId) ? msg.getReceiverId() : msg.getSenderId();
            if (!latestMessages.containsKey(otherId)) {
                latestMessages.put(otherId, msg);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Message> entry : latestMessages.entrySet()) {
            Long otherId = entry.getKey();
            Message latestMsg = entry.getValue();
            User otherUser = userMapper.selectById(otherId);
            if (otherUser == null) continue;

            LambdaQueryWrapper<Message> unreadWrapper = new LambdaQueryWrapper<>();
            unreadWrapper.eq(Message::getSenderId, otherId)
                    .eq(Message::getReceiverId, userId)
                    .eq(Message::getIsRead, 0);
            int unread = (int) count(unreadWrapper);

            Map<String, Object> map = new HashMap<>();
            map.put("userId", otherUser.getId());
            map.put("nickname", otherUser.getNickname());
            map.put("avatar", otherUser.getAvatar());
            map.put("lastMessage", latestMsg.getContent());
            map.put("lastTime", latestMsg.getCreateTime());
            map.put("unreadCount", unread);
            map.put("isSelf", latestMsg.getSenderId().equals(userId));
            result.add(map);
        }
        return result;
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId).eq(Message::getIsRead, 0);
        return (int) count(wrapper);
    }

    @Override
    @Transactional
    public void markAsRead(Long senderId, Long receiverId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getSenderId, senderId)
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getIsRead, 0);
        List<Message> unread = list(wrapper);
        for (Message msg : unread) {
            msg.setIsRead(1);
            updateById(msg);
        }
    }
}
