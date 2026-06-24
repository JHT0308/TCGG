-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '接收者ID',
    `from_user_id` BIGINT NOT NULL COMMENT '触发者ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: like/comment/reply/follow/message',
    `target_id` BIGINT DEFAULT NULL COMMENT '关联ID(帖子ID等)',
    `content` VARCHAR(200) NOT NULL COMMENT '通知内容',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读 0未读 1已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';
