package org.example.code20232122035.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_setting")
public class UserSetting {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer fontSize;
    private String theme;
    private Boolean notifyLike;
    private Boolean notifyComment;
    private Boolean notifyReply;
}
