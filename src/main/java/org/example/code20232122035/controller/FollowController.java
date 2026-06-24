package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.Result;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.FollowService;
import org.example.code20232122035.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/follow")
public class FollowController {
    private final FollowService followService;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public FollowController(FollowService followService, UserMapper userMapper, NotificationService notificationService) {
        this.followService = followService;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @GetMapping("/toggle")
    @ResponseBody
    public Result<String> toggleFollow(@RequestParam Long userId, HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        String msg = followService.toggleFollow(login.getId(), userId);
        if (msg.equals("关注成功")) {
            notificationService.notify(userId, login.getId(), "follow", login.getId(), "关注了你");
        }
        return Result.success(msg);
    }

    @GetMapping("/list")
    public String followList(@RequestParam(defaultValue = "followers") String tab,
                             @RequestParam(required = false) Long userId,
                             HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        Long targetUserId = userId != null ? userId : loginUser.getId();
        User targetUser = userId != null ? userMapper.selectById(userId) : loginUser;

        model.addAttribute("targetUser", targetUser);
        model.addAttribute("loginUser", loginUser);
        model.addAttribute("currentTab", tab);
        model.addAttribute("followerCount", followService.getFollowerCount(targetUserId));
        model.addAttribute("followingCount", followService.getFollowingCount(targetUserId));

        List<Long> followingIds = followService.getFollowings(loginUser.getId()).stream()
                .map(m -> (Long) m.get("id")).collect(Collectors.toList());
        model.addAttribute("followingIds", followingIds);

        if ("following".equals(tab)) {
            List<Map<String, Object>> followings = followService.getFollowings(targetUserId);
            model.addAttribute("userList", followings);
        } else {
            List<Map<String, Object>> followers = followService.getFollowers(targetUserId);
            model.addAttribute("userList", followers);
        }
        return "follow_list";
    }
}
