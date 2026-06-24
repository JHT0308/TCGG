package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.service.SiteSettingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/setting")
public class SettingController {
    private final SiteSettingService siteSettingService;

    public SettingController(SiteSettingService siteSettingService) {
        this.siteSettingService = siteSettingService;
    }

    private void checkAdmin(HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        if (login == null || login.getRole() != 1) throw new RuntimeException("无管理员权限");
    }

    @GetMapping("")
    public String settingsPage(HttpSession session, Model model) {
        checkAdmin(session);
        model.addAttribute("settings", siteSettingService.getAllSettings());
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "admin/setting";
    }

    @PostMapping("/save")
    public String saveSettings(@RequestParam String siteName,
                               @RequestParam String siteDesc,
                               @RequestParam String siteFooter,
                               @RequestParam String pageSize,
                               @RequestParam String siteKeywords,
                               HttpSession session) {
        checkAdmin(session);
        siteSettingService.setValue("siteName", siteName);
        siteSettingService.setValue("siteDesc", siteDesc);
        siteSettingService.setValue("siteFooter", siteFooter);
        siteSettingService.setValue("pageSize", pageSize);
        siteSettingService.setValue("siteKeywords", siteKeywords);
        return "redirect:/admin/setting";
    }
}
