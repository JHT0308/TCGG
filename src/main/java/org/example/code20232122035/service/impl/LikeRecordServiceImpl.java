package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.LikeRecord;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.mapper.LikeRecordMapper;
import org.example.code20232122035.mapper.TucaoMapper;
import org.example.code20232122035.service.LikeRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeRecordServiceImpl extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeRecordService {
    private final TucaoMapper tucaoMapper;

    public LikeRecordServiceImpl(TucaoMapper tucaoMapper) {
        this.tucaoMapper = tucaoMapper;
    }

    @Override
    public boolean isLiked(Long tucaoId, Long userId) {
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getTucaoId, tucaoId).eq(LikeRecord::getUserId, userId);
        return count(wrapper) > 0;
    }

    @Override
    @Transactional
    public String toggleLike(Long tucaoId, Long userId) {
        boolean hasLike = isLiked(tucaoId, userId);
        Tucao tucao = tucaoMapper.selectById(tucaoId);
        if (hasLike) {
            // 取消点赞
            LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LikeRecord::getTucaoId, tucaoId).eq(LikeRecord::getUserId, userId);
            remove(wrapper);
            tucao.setLikeCount(tucao.getLikeCount() - 1);
            tucaoMapper.updateById(tucao);
            return "取消点赞成功";
        } else {
            // 新增点赞
            LikeRecord record = new LikeRecord();
            record.setTucaoId(tucaoId);
            record.setUserId(userId);
            save(record);
            tucao.setLikeCount(tucao.getLikeCount() + 1);
            tucaoMapper.updateById(tucao);
            return "点赞成功";
        }
    }
}