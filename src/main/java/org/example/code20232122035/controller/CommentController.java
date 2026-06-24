package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.entity.Comment;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.service.CommentService;
import org.example.code20232122035.service.NotificationService;
import org.example.code20232122035.service.TucaoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/comment")
public class CommentController {
    private final CommentService commentService;
    private final TucaoService tucaoService;
    private final NotificationService notificationService;
    public CommentController(CommentService commentService, TucaoService tucaoService, NotificationService notificationService) {
        this.commentService = commentService;
        this.tucaoService = tucaoService;
        this.notificationService = notificationService;
    }

    @PostMapping("/add")
    public String addComment(@RequestParam Long tucaoId, @RequestParam String content,
                             @RequestParam(defaultValue = "0") Long parentId,
                             @RequestParam(defaultValue = "0") Long replyUserId,
                             HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        Comment comment = new Comment();
        comment.setTucaoId(tucaoId);
        comment.setUserId(login.getId());
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setReplyUserId(replyUserId);
        commentService.addComment(comment);
        Tucao tucao = tucaoService.getById(tucaoId);
        if (parentId > 0 && replyUserId > 0) {
            notificationService.notify(replyUserId, login.getId(), "reply", tucaoId, "回复了你的评论");
        } else if (tucao != null) {
            notificationService.notify(tucao.getUserId(), login.getId(), "comment", tucaoId, "评论了你的帖子");
        }
        return "redirect:/tucao/detail?id=" + tucaoId;
    }

    @GetMapping("/delete")
    public String deleteComment(@RequestParam Long commentId, @RequestParam Long tucaoId,
                               HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        commentService.deleteComment(commentId, login.getId());
        return "redirect:/tucao/detail?id=" + tucaoId;
    }
}
