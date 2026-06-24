package org.example.code20232122035.config;

import jakarta.servlet.http.HttpServletRequest;
import org.example.code20232122035.common.Result;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 全局异常捕获
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public Object handleException(RuntimeException e, HttpServletRequest req, Model model) {
        String xhr = req.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xhr)) {
            return Result.fail(e.getMessage());
        }
        model.addAttribute("msg", e.getMessage());
        model.addAttribute("url", req.getHeader("Referer"));
        return "common/error";
    }
}
