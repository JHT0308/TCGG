package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.Result;
import org.example.code20232122035.entity.Notification;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/notification")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        List<Notification> notifications = notificationService.getNotifications(loginUser.getId());
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(loginUser.getId()));
        return "notification_list";
    }

    @PostMapping("/read")
    @ResponseBody
    public Result<String> markRead(@RequestParam Long id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @PostMapping("/readAll")
    @ResponseBody
    public Result<String> markAllRead(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        notificationService.markAllAsRead(loginUser.getId());
        return Result.success();
    }

    @GetMapping("/unreadCount")
    @ResponseBody
    public Result<Integer> unreadCount(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        return Result.success(notificationService.getUnreadCount(loginUser.getId()));
    }
}
