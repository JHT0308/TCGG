package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.LikeRecord;

public interface LikeRecordService extends IService<LikeRecord> {
    // 点赞/取消点赞
    String toggleLike(Long tucaoId, Long userId);
    // 判断用户是否已点赞
    boolean isLiked(Long tucaoId, Long userId);
}