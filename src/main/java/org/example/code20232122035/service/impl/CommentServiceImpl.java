package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.Comment;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.CommentMapper;
import org.example.code20232122035.mapper.TucaoMapper;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    private final UserMapper userMapper;
    private final TucaoMapper tucaoMapper;

    public CommentServiceImpl(UserMapper userMapper, TucaoMapper tucaoMapper) {
        this.userMapper = userMapper;
        this.tucaoMapper = tucaoMapper;
    }

    @Override
    public List<Comment> getCommentByTucaoId(Long tucaoId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getTucaoId, tucaoId).orderByAsc(Comment::getCreateTime);
        List<Comment> commentList = baseMapper.selectList(wrapper);
        if (!commentList.isEmpty()) {
            Set<Long> userIds = commentList.stream().map(Comment::getUserId).collect(Collectors.toSet());
            Set<Long> replyUserIds = commentList.stream()
                    .filter(c -> c.getReplyUserId() != null && c.getReplyUserId() != 0)
                    .map(Comment::getReplyUserId).collect(Collectors.toSet());
            userIds.addAll(replyUserIds);
            Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            commentList.forEach(comment -> {
                User user = userMap.get(comment.getUserId());
                if (user != null) {
                    comment.setUserName(user.getNickname());
                    comment.setUserAvatar(user.getAvatar());
                }
                if (comment.getReplyUserId() != null && comment.getReplyUserId() != 0) {
                    User replyUser = userMap.get(comment.getReplyUserId());
                    if (replyUser != null) {
                        comment.setReplyUserName(replyUser.getNickname());
                    }
                }
            });
        }
        return commentList;
    }

    @Override
    @Transactional
    public void addComment(Comment comment) {
        save(comment);
        // 帖子评论数+1
        Tucao tucao = tucaoMapper.selectById(comment.getTucaoId());
        tucao.setCommentCount(tucao.getCommentCount() + 1);
        tucaoMapper.updateById(tucao);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long loginUserId) {
        Comment comment = getById(commentId);
        User loginUser = userMapper.selectById(loginUserId);
        // 评论本人/管理员可删
        if (!comment.getUserId().equals(loginUserId) && loginUser.getRole() != 1) {
            throw new RuntimeException("无权限删除该评论");
        }
        removeById(commentId);
        // 帖子评论数-1
        Tucao tucao = tucaoMapper.selectById(comment.getTucaoId());
        tucao.setCommentCount(tucao.getCommentCount() - 1);
        tucaoMapper.updateById(tucao);
    }
}