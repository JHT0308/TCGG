package org.example.code20232122035.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

/**
 * 本地文件上传工具
 */
public class FileUploadUtil {
    // 上传存储根路径
    public static final String UPLOAD_FOLDER = System.getProperty("user.dir") + File.separator + "src"
            + File.separator + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "upload";
    // 访问URL前缀
    public static final String UPLOAD_PREFIX = "/upload/";

    public static String upload(MultipartFile file) throws Exception {
        // 创建目录
        File dir = new File(UPLOAD_FOLDER);
        if (!dir.exists()) dir.mkdirs();
        // 获取后缀
        String original = file.getOriginalFilename();
        String suffix = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf(".")) : ".png";
        // 新文件名UUID防重
        String fileName = UUID.randomUUID() + suffix;
        File target = new File(dir, fileName);
        file.transferTo(target);
        return UPLOAD_PREFIX + fileName;
    }
}