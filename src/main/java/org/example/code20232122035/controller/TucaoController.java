package org.example.code20232122035.controller;

import jakarta.servlet.http.HttpSession;
import org.example.code20232122035.entity.Category;
import org.example.code20232122035.entity.Comment;
import org.example.code20232122035.entity.Tucao;
import org.example.code20232122035.entity.User;
import org.example.code20232122035.mapper.UserMapper;
import org.example.code20232122035.service.CategoryService;
import org.example.code20232122035.service.CommentService;
import org.example.code20232122035.service.FollowService;
import org.example.code20232122035.service.LikeRecordService;
import org.example.code20232122035.service.TucaoService;
import org.example.code20232122035.util.FileUploadUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/tucao")
public class TucaoController {
    private final TucaoService tucaoService;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final LikeRecordService likeRecordService;
    private final FollowService followService;
    private final UserMapper userMapper;
    public TucaoController(TucaoService tucaoService, CategoryService categoryService,
                           CommentService commentService, LikeRecordService likeRecordService,
                           FollowService followService, UserMapper userMapper) {
        this.tucaoService = tucaoService;
        this.categoryService = categoryService;
        this.commentService = commentService;
        this.likeRecordService = likeRecordService;
        this.followService = followService;
        this.userMapper = userMapper;
    }

    // 发帖页面
    @GetMapping("/publish")
    public String publishPage(Model model, HttpSession session) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        List<Category> list = categoryService.list(wrapper);
        model.addAttribute("categoryList", list);
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "publish";
    }

    // 提交发帖
    @PostMapping("/publish")
    public String publish(@RequestParam String title, @RequestParam String content,
                          @RequestParam Long categoryId, @RequestParam MultipartFile img,
                          @RequestParam(defaultValue = "0") Integer isAnonymous,
                          HttpSession session) throws Exception {
        User login = (User) session.getAttribute("loginUser");
        Tucao tucao = new Tucao();
        tucao.setTitle(title);
        tucao.setContent(content);
        tucao.setCategoryId(categoryId);
        tucao.setUserId(login.getId());
        tucao.setIsAnonymous(isAnonymous);
        if (!img.isEmpty()) {
            tucao.setImgUrl(FileUploadUtil.upload(img));
        }
        tucaoService.publish(tucao);
        return "redirect:/";
    }

    // 帖子详情
    @GetMapping("/detail")
    public String detail(@RequestParam Long id, Model model, HttpSession session) {
        Tucao tucao = tucaoService.getDetail(id);
        User login = (User) session.getAttribute("loginUser");
        List<Comment> commentList = commentService.getCommentByTucaoId(id);
        boolean isLiked = false;
        boolean isFollowing = false;
        if (login != null) {
            isLiked = likeRecordService.isLiked(id, login.getId());
            isFollowing = followService.isFollowing(login.getId(), tucao.getUserId());
        }
        model.addAttribute("tucao", tucao);
        model.addAttribute("loginUser", login);
        model.addAttribute("commentList", commentList);
        model.addAttribute("isLiked", isLiked);
        model.addAttribute("isFollowing", isFollowing);
        return "detail";
    }

    // 删除帖子
    @GetMapping("/delete")
    public String delete(@RequestParam Long id, HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        tucaoService.deleteTucao(id, login.getId());
        return "redirect:/";
    }

    // 我的帖子
    @GetMapping("/my")
    public String myPosts(@RequestParam(defaultValue = "1") Long pageNum,
                          HttpSession session, Model model) {
        User login = (User) session.getAttribute("loginUser");
        model.addAttribute("page", tucaoService.myPosts(login.getId(), pageNum));
        model.addAttribute("loginUser", login);
        return "my_posts";
    }

    // 查看他人主页
    @GetMapping("/personal")
    public String personalPage(@RequestParam Long userId,
                               @RequestParam(defaultValue = "1") Long pageNum,
                               HttpSession session, Model model) {
        User targetUser = userMapper.selectById(userId);
        if (targetUser == null) return "redirect:/";
        User login = (User) session.getAttribute("loginUser");
        model.addAttribute("targetUser", targetUser);
        model.addAttribute("loginUser", login);
        model.addAttribute("page", tucaoService.myPosts(userId, pageNum));
        model.addAttribute("followerCount", followService.getFollowerCount(userId));
        model.addAttribute("followingCount", followService.getFollowingCount(userId));
        model.addAttribute("postCount", tucaoService.myPosts(userId, 1L).getTotal());
        boolean isFollowing = false;
        if (login != null) {
            isFollowing = followService.isFollowing(login.getId(), userId);
        }
        model.addAttribute("isFollowing", isFollowing);
        return "user_profile";
    }

    // 编辑帖子页面
    @GetMapping("/edit")
    public String editPage(@RequestParam Long id, Model model, HttpSession session) {
        Tucao tucao = tucaoService.getById(id);
        User login = (User) session.getAttribute("loginUser");
        if (!tucao.getUserId().equals(login.getId())) throw new RuntimeException("无权限编辑");
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort).orderByAsc(Category::getId);
        model.addAttribute("tucao", tucao);
        model.addAttribute("categoryList", categoryService.list(wrapper));
        model.addAttribute("loginUser", login);
        return "edit";
    }

    // 提交编辑
    @PostMapping("/edit")
    public String edit(@RequestParam Long id, @RequestParam String title,
                       @RequestParam String content, @RequestParam Long categoryId,
                       @RequestParam(defaultValue = "0") Integer isAnonymous,
                       @RequestParam(required = false) MultipartFile img,
                       HttpSession session) throws Exception {
        User login = (User) session.getAttribute("loginUser");
        Tucao tucao = tucaoService.getById(id);
        if (!tucao.getUserId().equals(login.getId())) throw new RuntimeException("无权限编辑");
        tucao.setTitle(title);
        tucao.setContent(content);
        tucao.setCategoryId(categoryId);
        tucao.setIsAnonymous(isAnonymous);
        if (img != null && !img.isEmpty()) {
            tucao.setImgUrl(FileUploadUtil.upload(img));
        }
        tucaoService.updateTucao(tucao);
        return "redirect:/tucao/detail?id=" + id;
    }
}