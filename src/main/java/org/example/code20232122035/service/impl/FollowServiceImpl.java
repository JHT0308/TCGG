package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.Follow;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.FollowMapper;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.FollowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {
    private final UserMapper userMapper;

    public FollowServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, followerId).eq(Follow::getFollowingId, followingId);
        return count(wrapper) > 0;
    }

    @Override
    @Transactional
    public String toggleFollow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }
        boolean hasFollow = isFollowing(followerId, followingId);
        if (hasFollow) {
            LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Follow::getFollowerId, followerId).eq(Follow::getFollowingId, followingId);
            remove(wrapper);
            return "取消关注成功";
        } else {
            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFollowingId(followingId);
            save(follow);
            return "关注成功";
        }
    }

    @Override
    public int getFollowerCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowingId, userId);
        return (int) count(wrapper);
    }

    @Override
    public int getFollowingCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId);
        return (int) count(wrapper);
    }

    @Override
    public List<Map<String, Object>> getFollowers(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowingId, userId).orderByDesc(Follow::getCreateTime);
        List<Follow> follows = list(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Follow f : follows) {
            User user = userMapper.selectById(f.getFollowerId());
            if (user != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", user.getId());
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
                map.put("username", user.getUsername());
                map.put("followTime", f.getCreateTime());
                result.add(map);
            }
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getFollowings(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId).orderByDesc(Follow::getCreateTime);
        List<Follow> follows = list(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Follow f : follows) {
            User user = userMapper.selectById(f.getFollowingId());
            if (user != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", user.getId());
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
                map.put("username", user.getUsername());
                map.put("followTime", f.getCreateTime());
                result.add(map);
            }
        }
        return result;
    }
}
