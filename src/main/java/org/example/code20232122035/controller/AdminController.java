package org.example.code20232122035.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpSession;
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
import org.example.code20232122035.service.CategoryService;
import org.example.code20232122035.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final CategoryService categoryService;
    private final TucaoMapper tucaoMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final CommentMapper commentMapper;
    private final LikeRecordMapper likeRecordMapper;

    public AdminController(UserService userService, CategoryService categoryService,
                           TucaoMapper tucaoMapper, UserMapper userMapper,
                           CategoryMapper categoryMapper, CommentMapper commentMapper,
                           LikeRecordMapper likeRecordMapper) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.tucaoMapper = tucaoMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.commentMapper = commentMapper;
        this.likeRecordMapper = likeRecordMapper;
    }

    private void checkAdmin(HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        if (login == null || login.getRole() != 1) throw new RuntimeException("无管理员权限");
    }

    @GetMapping("/index")
    public String adminIndex() {
        return "redirect:/admin/tucao";
    }

    @GetMapping("/tucao")
    public String tucaoList(@RequestParam(defaultValue = "1") Long pageNum,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Long categoryId,
                            HttpSession session, Model model) {
        checkAdmin(session);
        Page<Tucao> page = new Page<>(pageNum, 10);
        LambdaQueryWrapper<Tucao> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Tucao::getTitle, keyword.trim())
                    .or().like(Tucao::getContent, keyword.trim()));
        }
        if (categoryId != null) {
            wrapper.eq(Tucao::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Tucao::getCreateTime);
        IPage<Tucao> tucaoPage = tucaoMapper.selectPage(page, wrapper);
        List<Tucao> records = tucaoPage.getRecords();
        if (!records.isEmpty()) {
            Set<Long> userIds = records.stream().map(Tucao::getUserId).collect(Collectors.toSet());
            Set<Long> categoryIds = records.stream().map(Tucao::getCategoryId).collect(Collectors.toSet());
            Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                    .collect(Collectors.toMap(Category::getId, c -> c));
            records.forEach(t -> {
                User user = userMap.get(t.getUserId());
                Category category = categoryMap.get(t.getCategoryId());
                t.setUserName(user != null ? user.getNickname() : "已删除");
                t.setCategoryName(category != null ? category.getName() : "未知");
            });
        }
        LambdaQueryWrapper<Category> catWrapper = new LambdaQueryWrapper<>();
        catWrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        model.addAttribute("page", tucaoPage);
        model.addAttribute("list", categoryService.list(catWrapper));
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "admin/tucao";
    }

    @PostMapping("/tucao/delete")
    public String deleteTucao(@RequestParam Long id, HttpSession session) {
        checkAdmin(session);
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getTucaoId, id));
        likeRecordMapper.delete(new LambdaQueryWrapper<LikeRecord>().eq(LikeRecord::getTucaoId, id));
        tucaoMapper.deleteById(id);
        return "redirect:/admin/tucao";
    }

    @GetMapping("/user")
    public String userList(HttpSession session, Model model) {
        checkAdmin(session);
        model.addAttribute("list", userService.list());
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "admin/user";
    }

    @PostMapping("/user/delete")
    public String deleteUser(@RequestParam Long id, HttpSession session) {
        checkAdmin(session);
        userService.removeById(id);
        return "redirect:/admin/user";
    }

    @PostMapping("/user/add")
    public String addUser(@RequestParam String username,
                          @RequestParam String nickname,
                          @RequestParam String password,
                          @RequestParam(defaultValue = "0") Integer role,
                          HttpSession session) {
        checkAdmin(session);
        userService.addUser(username, password, nickname, role);
        return "redirect:/admin/user";
    }

    @PostMapping("/user/role")
    public String updateRole(@RequestParam Long id, @RequestParam Integer role, HttpSession session) {
        checkAdmin(session);
        User user = userService.getById(id);
        user.setRole(role);
        userService.updateById(user);
        return "redirect:/admin/user";
    }

    @GetMapping("/category")
    public String categoryList(HttpSession session, Model model) {
        checkAdmin(session);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        model.addAttribute("list", categoryService.list(wrapper));
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "admin/category";
    }

    @PostMapping("/category/add")
    public String addCategory(@RequestParam String categoryName,
                              @RequestParam(defaultValue = "0") Integer sort,
                              HttpSession session) {
        checkAdmin(session);
        Category category = new Category();
        category.setName(categoryName);
        category.setSort(sort);
        categoryService.save(category);
        return "redirect:/admin/category";
    }

    @PostMapping("/category/update")
    public String updateCategory(@RequestParam Long id, @RequestParam String categoryName,
                                 @RequestParam Integer sort, HttpSession session) {
        checkAdmin(session);
        Category category = categoryService.getById(id);
        category.setName(categoryName);
        category.setSort(sort);
        categoryService.updateById(category);
        return "redirect:/admin/category";
    }

    @PostMapping("/category/delete")
    public String deleteCategory(@RequestParam Long id, HttpSession session) {
        checkAdmin(session);
        categoryService.removeById(id);
        return "redirect:/admin/category";
    }
}
