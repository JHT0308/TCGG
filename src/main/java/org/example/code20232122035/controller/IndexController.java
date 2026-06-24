package org.example.code20232122035.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.common.PageQuery;
import org.example.code20232122035.entity.Category;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.service.CategoryService;
import org.example.code20232122035.service.SiteSettingService;
import org.example.code20232122035.service.TucaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@Controller
public class IndexController {
    private final TucaoService tucaoService;
    private final CategoryService categoryService;
    private final SiteSettingService siteSettingService;

    public IndexController(TucaoService tucaoService, CategoryService categoryService, SiteSettingService siteSettingService) {
        this.tucaoService = tucaoService;
        this.categoryService = categoryService;
        this.siteSettingService = siteSettingService;
    }

    @GetMapping("/login")
    public RedirectView loginRedirect() { return new RedirectView("/user/login"); }

    @GetMapping("/register")
    public RedirectView registerRedirect() { return new RedirectView("/user/register"); }

    @GetMapping("/")
    public String index(Model model, PageQuery query, HttpSession session) {
        // 从站点设置读取每页条数
        if (query.getPageSize() == null || query.getPageSize() == 10L) {
            String pageSizeStr = siteSettingService.getValue("pageSize");
            if (pageSizeStr != null && !pageSizeStr.isEmpty()) {
                query.setPageSize(Long.parseLong(pageSizeStr));
            }
        }
        // 加载分类
        LambdaQueryWrapper<Category> catWrapper = new LambdaQueryWrapper<>();
        catWrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        List<Category> categoryList = categoryService.list(catWrapper);
        model.addAttribute("categoryList", categoryList);
        // 分页帖子
        Page<Tucao> page = tucaoService.pageList(query);
        model.addAttribute("page", page);
        model.addAttribute("query", query);
        // 登录用户
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("loginUser", loginUser);
        return "index";
    }
}