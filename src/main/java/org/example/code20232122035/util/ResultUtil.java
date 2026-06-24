package org.example.code20232122035.util;

import org.springframework.ui.Model;

/**
 * 页面消息提示工具
 */
public class ResultUtil {
    public static void successMsg(Model model, String msg, String url) {
        model.addAttribute("msg", msg);
        model.addAttribute("url", url);
    }
    public static void failMsg(Model model, String msg, String url) {
        model.addAttribute("msg", msg);
        model.addAttribute("url", url);
    }
}