package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.Result;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.service.LikeRecordService;
import org.example.code20232122035.service.NotificationService;
import org.example.code20232122035.service.TucaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/like")
public class LikeController {
    private final LikeRecordService likeRecordService;
    private final TucaoService tucaoService;
    private final NotificationService notificationService;
    public LikeController(LikeRecordService likeRecordService, TucaoService tucaoService, NotificationService notificationService) {
        this.likeRecordService = likeRecordService;
        this.tucaoService = tucaoService;
        this.notificationService = notificationService;
    }

    @GetMapping("/toggle")
    @ResponseBody
    public Result<String> toggleLike(@RequestParam Long tucaoId, HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        String msg = likeRecordService.toggleLike(tucaoId, login.getId());
        if (msg.equals("点赞成功")) {
            Tucao tucao = tucaoService.getById(tucaoId);
            if (tucao != null) {
                notificationService.notify(tucao.getUserId(), login.getId(), "like", tucaoId, "赞了你的帖子");
            }
        }
        return Result.success(msg);
    }
}
