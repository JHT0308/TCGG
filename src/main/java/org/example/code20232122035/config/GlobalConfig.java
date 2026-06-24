package org.example.code20232122035.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.entity.UserSetting;
import org.example.code20232122035.mapper.UserSettingMapper;
import org.example.code20232122035.service.SiteSettingService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@ControllerAdvice
public class GlobalConfig {
    private final SiteSettingService siteSettingService;
    private final UserSettingMapper userSettingMapper;

    public GlobalConfig(SiteSettingService siteSettingService, UserSettingMapper userSettingMapper) {
        this.siteSettingService = siteSettingService;
        this.userSettingMapper = userSettingMapper;
    }

    @ModelAttribute
    public void addGlobalAttributes(Map<String, Object> model, HttpSession session) {
        model.put("siteSettings", siteSettingService.getAllSettings());
        User loginUser = (User) session.getAttribute("loginUser");
        model.put("loginUser", loginUser);
        if (loginUser != null) {
            LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserSetting::getUserId, loginUser.getId());
            UserSetting setting = userSettingMapper.selectOne(wrapper);
            if (setting == null) {
                setting = new UserSetting();
                setting.setFontSize(14);
                setting.setTheme("light");
            }
            model.put("userSetting", setting);
        } else {
            UserSetting defaultSetting = new UserSetting();
            defaultSetting.setFontSize(14);
            defaultSetting.setTheme("light");
            model.put("userSetting", defaultSetting);
        }
    }
}
