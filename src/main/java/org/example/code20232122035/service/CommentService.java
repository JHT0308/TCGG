package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.entity.Comment;
import java.util.List;

public interface CommentService extends IService<Comment> {
    // 查询帖子所有评论（一级+二级回复）
    List<Comment> getCommentByTucaoId(Long tucaoId);
    // 新增评论/回复
    void addComment(Comment comment);
    // 删除评论
    void deleteComment(Long commentId, Long loginUserId);
}