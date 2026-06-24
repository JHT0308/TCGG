package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.SiteSetting;
import org.example.code20232122035.mapper.SiteSettingMapper;
import org.example.code20232122035.service.SiteSettingService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SiteSettingServiceImpl extends ServiceImpl<SiteSettingMapper, SiteSetting> implements SiteSettingService {

    @Override
    public String getValue(String key) {
        LambdaQueryWrapper<SiteSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SiteSetting::getSettingKey, key);
        SiteSetting setting = getOne(wrapper);
        return setting != null ? setting.getSettingValue() : "";
    }

    @Override
    public void setValue(String key, String value) {
        LambdaQueryWrapper<SiteSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SiteSetting::getSettingKey, key);
        SiteSetting setting = getOne(wrapper);
        if (setting != null) {
            setting.setSettingValue(value);
            updateById(setting);
        } else {
            SiteSetting newSetting = new SiteSetting();
            newSetting.setSettingKey(key);
            newSetting.setSettingValue(value);
            save(newSetting);
        }
    }

    @Override
    public Map<String, String> getAllSettings() {
        List<SiteSetting> settings = list();
        Map<String, String> map = new LinkedHashMap<>();
        settings.forEach(s -> map.put(s.getSettingKey(), s.getSettingValue()));
        return map;
    }
}
