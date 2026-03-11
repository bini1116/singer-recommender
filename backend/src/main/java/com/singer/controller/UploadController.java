package com.singer.controller;

import com.singer.common.Result;
import com.singer.exception.BusinessException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/**
 * 文件上传Controller
 */
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return Result.success("上传成功", saveFile(file, "avatars"));
    }

    @PostMapping("/singer")
    public Result<String> uploadSingerImage(@RequestParam("file") MultipartFile file,
                                            HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            throw new BusinessException(403, "无权限上传歌手图片");
        }
        return Result.success("上传成功", saveFile(file, "singers"));
    }

    private String saveFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFilename);
        String safeExtension = extension == null ? "jpg" : extension.toLowerCase(Locale.ROOT);
        if (!safeExtension.matches("jpg|jpeg|png|gif|webp")) {
            throw new BusinessException(400, "仅支持 jpg/jpeg/png/gif/webp 图片格式");
        }

        String filename = UUID.randomUUID() + "." + safeExtension;
        Path uploadDir = Paths.get("uploads", folder);
        Path target = uploadDir.resolve(filename);

        try {
            Files.createDirectories(uploadDir);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException(500, "文件上传失败");
        }

        return "/uploads/" + folder + "/" + filename;
    }
}
