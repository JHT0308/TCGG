package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.Follow;

import java.util.List;
import java.util.Map;

public interface FollowService extends IService<Follow> {
    String toggleFollow(Long followerId, Long followingId);
    boolean isFollowing(Long followerId, Long followingId);
    int getFollowerCount(Long userId);
    int getFollowingCount(Long userId);
    List<Map<String, Object>> getFollowers(Long userId);
    List<Map<String, Object>> getFollowings(Long userId);
}
