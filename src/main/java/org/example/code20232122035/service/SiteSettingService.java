package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.SiteSetting;

import java.util.Map;

public interface SiteSettingService extends IService<SiteSetting> {
    String getValue(String key);
    void setValue(String key, String value);
    Map<String, String> getAllSettings();
}
