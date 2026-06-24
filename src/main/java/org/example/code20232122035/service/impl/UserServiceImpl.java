package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.UserService;
import org.example.code20232122035.util.Md5Util;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public void register(String username, String password, String nickname) {
        User exist = getByUsername(username);
        if (exist != null) throw new RuntimeException("用户名已被注册");
        User user = new User();
        user.setUsername(username);
        user.setPassword(Md5Util.encrypt(password));
        user.setNickname(nickname);
        user.setAvatar("/upload/default_avatar.png");
        user.setRole(0);
        save(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (!user.getPassword().equals(Md5Util.encrypt(oldPassword))) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(Md5Util.encrypt(newPassword));
        updateById(user);
    }

    @Override
    public void addUser(String username, String password, String nickname, Integer role) {
        User exist = getByUsername(username);
        if (exist != null) throw new RuntimeException("用户名已存在");
        User user = new User();
        user.setUsername(username);
        user.setPassword(Md5Util.encrypt(password));
        user.setNickname(nickname);
        user.setAvatar("/upload/default_avatar.png");
        user.setRole(role);
        save(user);
    }
}