package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    void register(String username, String password, String nickname);
    void changePassword(Long userId, String oldPassword, String newPassword);
    void addUser(String username, String password, String nickname, Integer role);
}