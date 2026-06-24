package org.example.code20232122035.common;

import lombok.Data;

/**
 * 分页通用参数
 */
@Data
public class PageQuery {
    private Long pageNum = 1L;
    private Long pageSize = 10L;
    private Long categoryId;
    private String sortType;
    private String keyword;
}