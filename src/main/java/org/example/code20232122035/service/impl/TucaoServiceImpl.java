package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.common.PageQuery;
import org.example.code20232122035.entity.Category;
import org.example.code20232122035.entity.Comment;
import org.example.code20232122035.entity.LikeRecord;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.CategoryMapper;
import org.example.code20232122035.mapper.CommentMapper;
import org.example.code20232122035.mapper.LikeRecordMapper;
import org.example.code20232122035.mapper.TucaoMapper;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.TucaoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TucaoServiceImpl extends ServiceImpl<TucaoMapper, Tucao> implements TucaoService {
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final CommentMapper commentMapper;
    private final LikeRecordMapper likeRecordMapper;

    public TucaoServiceImpl(UserMapper userMapper, CategoryMapper categoryMapper,
                            CommentMapper commentMapper, LikeRecordMapper likeRecordMapper) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.commentMapper = commentMapper;
        this.likeRecordMapper = likeRecordMapper;
    }

    @Override
    public Page<Tucao> pageList(PageQuery query) {
        Page<Tucao> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Tucao> wrapper = new LambdaQueryWrapper<>();
        // 关键词搜索
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.and(w -> w.like(Tucao::getTitle, query.getKeyword().trim())
                    .or().like(Tucao::getContent, query.getKeyword().trim()));
        }
        // 分类筛选
        if (query.getCategoryId() != null) {
            wrapper.eq(Tucao::getCategoryId, query.getCategoryId());
        }
        // 排序
        if ("hot".equals(query.getSortType())) {
            wrapper.orderByDesc(Tucao::getLikeCount, Tucao::getCreateTime);
        } else {
            wrapper.orderByDesc(Tucao::getCreateTime);
        }
        IPage<Tucao> tucaoPage = baseMapper.selectPage(page, wrapper);
        List<Tucao> records = tucaoPage.getRecords();
        if (!records.isEmpty()) {
            Set<Long> userIds = records.stream().map(Tucao::getUserId).collect(Collectors.toSet());
            Set<Long> categoryIds = records.stream().map(Tucao::getCategoryId).collect(Collectors.toSet());
            Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                    .collect(Collectors.toMap(Category::getId, c -> c));
            records.forEach(tucao -> {
                User user = userMap.get(tucao.getUserId());
                Category category = categoryMap.get(tucao.getCategoryId());
                if (user != null) {
                    if (tucao.getIsAnonymous() != null && tucao.getIsAnonymous() == 1) {
                        tucao.setUserName("匿名用户");
                        tucao.setUserAvatar("/upload/default_avatar.png");
                    } else {
                        tucao.setUserName(user.getNickname());
                        tucao.setUserAvatar(user.getAvatar());
                    }
                }
                if (category != null) {
                    tucao.setCategoryName(category.getName());
                }
            });
        }
        return (Page<Tucao>) tucaoPage;
    }

    @Override
    public Tucao getDetail(Long tucaoId) {
        Tucao tucao = baseMapper.selectById(tucaoId);
        if (tucao == null) throw new RuntimeException("帖子不存在");
        User user = userMapper.selectById(tucao.getUserId());
        Category category = categoryMapper.selectById(tucao.getCategoryId());
        if (tucao.getIsAnonymous() != null && tucao.getIsAnonymous() == 1) {
            tucao.setUserName("匿名用户");
            tucao.setUserAvatar("/upload/default_avatar.png");
        } else {
            tucao.setUserName(user.getNickname());
            tucao.setUserAvatar(user.getAvatar());
        }
        tucao.setCategoryName(category.getName());
        return tucao;
    }

    @Override
    @Transactional
    public void publish(Tucao tucao) {
        tucao.setLikeCount(0);
        tucao.setCommentCount(0);
        save(tucao);
    }

    @Override
    public Page<Tucao> myPosts(Long userId, Long pageNum) {
        Page<Tucao> page = new Page<>(pageNum, 10L);
        LambdaQueryWrapper<Tucao> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tucao::getUserId, userId).orderByDesc(Tucao::getCreateTime);
        IPage<Tucao> tucaoPage = baseMapper.selectPage(page, wrapper);
        List<Tucao> records = tucaoPage.getRecords();
        if (!records.isEmpty()) {
            Set<Long> categoryIds = records.stream().map(Tucao::getCategoryId).collect(Collectors.toSet());
            Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                    .collect(Collectors.toMap(Category::getId, c -> c));
            records.forEach(tucao -> {
                Category category = categoryMap.get(tucao.getCategoryId());
                if (category != null) {
                    tucao.setCategoryName(category.getName());
                }
            });
        }
        return (Page<Tucao>) tucaoPage;
    }

    @Override
    @Transactional
    public void updateTucao(Tucao tucao) {
        updateById(tucao);
    }

    @Override
    @Transactional
    public void deleteTucao(Long tucaoId, Long loginUserId) {
        Tucao tucao = getById(tucaoId);
        User loginUser = userMapper.selectById(loginUserId);
        // 仅帖子本人 或 管理员可删除
        if (!tucao.getUserId().equals(loginUserId) && loginUser.getRole() != 1) {
            throw new RuntimeException("无权限删除该帖子");
        }
        // 先删关联的评论和点赞
        commentMapper.delete(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTucaoId, tucaoId));
        likeRecordMapper.delete(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getTucaoId, tucaoId));
        removeById(tucaoId);
    }
}