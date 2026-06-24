package org.example.code20232122035.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.Result;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.entity.UserSetting;
import org.example.code20232122035.mapper.UserSettingMapper;
import org.example.code20232122035.service.FollowService;
import org.example.code20232122035.service.UserService;
import org.example.code20232122035.util.FileUploadUtil;
import org.example.code20232122035.util.Md5Util;
import org.example.code20232122035.util.ResultUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final UserSettingMapper userSettingMapper;
    private final FollowService followService;
    public UserController(UserService userService, UserSettingMapper userSettingMapper, FollowService followService) {
        this.userService = userService;
        this.userSettingMapper = userSettingMapper;
        this.followService = followService;
    }

    // 登录页跳转
    @GetMapping("/login")
    public String loginPage() { return "login"; }

    // 登录提交
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        User user = userService.getByUsername(username);
        if (user == null || !user.getPassword().equals(Md5Util.encrypt(password))) {
            ResultUtil.failMsg(model, "用户名或密码错误", "/login");
            return "common/msg";
        }
        session.setAttribute("loginUser", user);
        return "redirect:/";
    }

    // 注册页
    @GetMapping("/register")
    public String registerPage() { return "register"; }

    // 注册提交
    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam String nickname, Model model) {
        try {
            userService.register(username, password, nickname);
            ResultUtil.successMsg(model, "注册成功，请登录", "/user/login");
        } catch (Exception e) {
            ResultUtil.failMsg(model, e.getMessage(), "/user/register");
        }
        return "common/msg";
    }

    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loginUser");
        return "redirect:/";
    }

    // 个人中心
    @GetMapping("/personal")
    public String personal(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("user", loginUser);
        model.addAttribute("followerCount", followService.getFollowerCount(loginUser.getId()));
        model.addAttribute("followingCount", followService.getFollowingCount(loginUser.getId()));
        return "personal";
    }

    // 个人设置
    @GetMapping("/settings")
    public String settings(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("user", loginUser);
        UserSetting setting = getOrCreateSetting(loginUser.getId());
        model.addAttribute("setting", setting);
        return "user_settings";
    }

    // 保存个人设置
    @PostMapping("/saveSettings")
    public String saveSettings(@RequestParam(defaultValue = "14") Integer fontSize,
                               @RequestParam(defaultValue = "light") String theme,
                               @RequestParam(defaultValue = "false") String notifyLike,
                               @RequestParam(defaultValue = "false") String notifyComment,
                               @RequestParam(defaultValue = "false") String notifyReply,
                               HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        UserSetting setting = getOrCreateSetting(loginUser.getId());
        setting.setFontSize(fontSize);
        setting.setTheme(theme);
        setting.setNotifyLike("true".equals(notifyLike));
        setting.setNotifyComment("true".equals(notifyComment));
        setting.setNotifyReply("true".equals(notifyReply));
        userSettingMapper.updateById(setting);
        model.addAttribute("user", loginUser);
        model.addAttribute("setting", setting);
        model.addAttribute("saveSuccess", true);
        return "user_settings";
    }

    private UserSetting getOrCreateSetting(Long userId) {
        LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSetting::getUserId, userId);
        UserSetting setting = userSettingMapper.selectOne(wrapper);
        if (setting == null) {
            setting = new UserSetting();
            setting.setUserId(userId);
            setting.setFontSize(14);
            setting.setTheme("light");
            setting.setNotifyLike(true);
            setting.setNotifyComment(true);
            setting.setNotifyReply(true);
            userSettingMapper.insert(setting);
        }
        return setting;
    }

    // 头像上传AJAX接口
    @PostMapping("/uploadAvatar")
    @ResponseBody
    public Result<String> uploadAvatar(@RequestParam MultipartFile file, HttpSession session) throws Exception {
        String url = FileUploadUtil.upload(file);
        User loginUser = (User) session.getAttribute("loginUser");
        loginUser.setAvatar(url);
        userService.updateById(loginUser);
        session.setAttribute("loginUser", loginUser);
        return Result.success(url);
    }

    // 修改个人信息
    @PostMapping("/updateInfo")
    public String updateInfo(@RequestParam String nickname, @RequestParam String phone,
                             HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        loginUser.setNickname(nickname);
        loginUser.setPhone(phone);
        userService.updateById(loginUser);
        session.setAttribute("loginUser", loginUser);
        return "redirect:/user/personal";
    }

    // 修改密码
    @PostMapping("/changePassword")
    public String changePassword(@RequestParam String oldPassword, @RequestParam String newPassword,
                                 @RequestParam String confirmPassword, HttpSession session, Model model) {
        if (!newPassword.equals(confirmPassword)) {
            ResultUtil.failMsg(model, "两次密码不一致", "/user/personal");
            return "common/msg";
        }
        try {
            User loginUser = (User) session.getAttribute("loginUser");
            userService.changePassword(loginUser.getId(), oldPassword, newPassword);
            ResultUtil.successMsg(model, "密码修改成功，请重新登录", "/user/logout");
        } catch (Exception e) {
            ResultUtil.failMsg(model, e.getMessage(), "/user/personal");
        }
        return "common/msg";
    }
}