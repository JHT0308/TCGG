package org.example.code20232122035.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.code20232122035.common.PageQuery;
import org.example.code20232122035.entity.Tucao;

public interface TucaoService extends IService<Tucao> {
    Page<Tucao> pageList(PageQuery query);
    Page<Tucao> myPosts(Long userId, Long pageNum);
    Tucao getDetail(Long tucaoId);
    void publish(Tucao tucao);
    void updateTucao(Tucao tucao);
    void deleteTucao(Long tucaoId, Long loginUserId);
}
