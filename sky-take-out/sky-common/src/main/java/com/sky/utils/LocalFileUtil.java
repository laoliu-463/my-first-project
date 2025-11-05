package com.sky.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 本地文件上传工具类
 * 提供本地文件上传功能，将文件保存到本地服务器
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@AllArgsConstructor
@Slf4j
public class LocalFileUtil {

    /**
     * 本地上传路径，文件保存的目录路径
     */
    private String uploadPath;
    
    /**
     * 访问URL前缀，用于生成文件访问URL
     */
    private String accessUrl;

    /**
     * 文件上传到本地
     * 将文件字节数组保存到本地服务器指定目录，并返回文件访问URL
     * 
     * @param bytes 文件字节数组
     * @param fileName 文件名（包含扩展名）
     * @return String 文件访问URL，格式为：accessUrl/fileName
     * @throws RuntimeException 文件上传失败时抛出运行时异常
     */
    public String upload(byte[] bytes, String fileName) {
        try {
            // 确保上传目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
                log.info("创建上传目录：{}", uploadPath);
            }

            // 构建文件完整路径
            String filePath = uploadPath + File.separator + fileName;
            File file = new File(filePath);

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(bytes);
                log.info("文件上传成功，保存路径：{}", filePath);
            }

            // 返回访问URL
            String fileUrl = accessUrl + "/" + fileName;
            log.info("文件访问URL：{}", fileUrl);
            return fileUrl;

        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }
}
