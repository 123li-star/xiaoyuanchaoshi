package com.xiaoyuanchaoshi.controller;

import com.xiaoyuanchaoshi.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path fullPath = Paths.get(uploadPath, datePath).toAbsolutePath();
            logger.info("上传路径: {}", fullPath);
            
            if (!Files.exists(fullPath)) {
                boolean created = fullPath.toFile().mkdirs();
                if (!created) {
                    logger.error("目录创建失败: {}", fullPath);
                    return Result.error("目录创建失败");
                }
                logger.info("目录创建成功: {}", fullPath);
            }
            
            Path destFile = fullPath.resolve(newFilename);
            logger.info("目标文件: {}", destFile);
            
            file.transferTo(destFile.toFile());
            logger.info("文件上传成功: {}", destFile);
            
            String url = "/uploads/" + datePath + "/" + newFilename;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("filename", newFilename);
            
            return Result.success(result);
        } catch (IOException e) {
            logger.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("文件上传异常", e);
            return Result.error("文件上传异常: " + e.getMessage());
        }
    }
}
