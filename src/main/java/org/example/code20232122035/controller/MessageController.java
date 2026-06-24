package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.Result;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.MessageService;
import org.example.code20232122035.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/message")
public class MessageController {
    private static final Logger log = LoggerFactory.getLogger(MessageController.class);
    private final MessageService messageService;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public MessageController(MessageService messageService, UserMapper userMapper, NotificationService notificationService) {
        this.messageService = messageService;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @GetMapping("/list")
    public String messageList(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        List<Map<String, Object>> conversations = messageService.getConversationList(loginUser.getId());
        model.addAttribute("conversations", conversations);
        model.addAttribute("unreadCount", messageService.getUnreadCount(loginUser.getId()));
        return "message_list";
    }

    @GetMapping("/chat")
    public String chat(@RequestParam Long toUserId, HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        User toUser = userMapper.selectById(toUserId);
        if (toUser == null) {
            return "redirect:/message/list";
        }
        List<Map<String, Object>> messages = messageService.getConversation(loginUser.getId(), toUserId);
        messageService.markAsRead(toUserId, loginUser.getId());

        model.addAttribute("toUser", toUser);
        model.addAttribute("loginUser", loginUser);
        model.addAttribute("messages", messages);
        model.addAttribute("unreadCount", messageService.getUnreadCount(loginUser.getId()));
        return "message_chat";
    }

    @PostMapping("/send")
    @ResponseBody
    public Result<String> sendMessage(@RequestParam Long receiverId, @RequestParam String content,
                                      HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        log.info("私信发送: senderId={}, receiverId={}, content={}", loginUser.getId(), receiverId, content);
        try {
            messageService.sendMessage(loginUser.getId(), receiverId, content);
            notificationService.notify(receiverId, loginUser.getId(), "message", receiverId, "给你发了一条私信");
            return Result.success("发送成功");
        } catch (Exception e) {
            log.error("私信发送失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/unreadCount")
    @ResponseBody
    public Result<Integer> getUnreadCount(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        return Result.success(messageService.getUnreadCount(loginUser.getId()));
    }
}
