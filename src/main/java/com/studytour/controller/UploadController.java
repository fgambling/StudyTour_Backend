package com.studytour.controller;

import com.studytour.dto.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.dir:uploads}")
    private String uploadDir;

    @Value("${upload.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    private static final java.util.Set<String> ALLOWED_EXT = java.util.Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");
    private static final java.util.Set<String> ALLOWED_TYPES = java.util.Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) return Result.error(400, "文件为空");

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".")).toLowerCase();
        }

        // 类型校验
        String contentType = file.getContentType();
        if (!ALLOWED_EXT.contains(ext) || contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            return Result.error(400, "只支持 jpg/png/gif/webp 格式");
        }

        // 大小校验（5MB）
        if (file.getSize() > 5L * 1024 * 1024) {
            return Result.error(400, "图片大小不能超过 5MB");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        File dir = new File(uploadDir).getAbsoluteFile();
        if (!dir.exists()) dir.mkdirs();
        file.transferTo(new File(dir, filename).getAbsoluteFile());
        return Result.success(baseUrl + "/" + filename);
    }
}
