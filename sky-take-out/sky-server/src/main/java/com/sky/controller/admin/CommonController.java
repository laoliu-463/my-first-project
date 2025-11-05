package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.LocalFileUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * 通用接口控制器
 * 提供通用功能的接口，包括文件上传等
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Autowired
    private LocalFileUtil localFileUtil;

    /**
     * 文件上传
     * 上传文件到本地存储，支持图片、文档等文件类型
     * 使用UUID生成唯一文件名，避免文件名冲突
     *
     * @param file 上传的文件，MultipartFile类型
     * @return Result<String> 文件访问路径，用于前端显示或下载
     * @throws IOException 文件读取失败
     */
    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}", file.getOriginalFilename());

        try {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            // 获取文件扩展名
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            // 使用 UUID 生成新的文件名，避免文件名重复
            String objectName = UUID.randomUUID().toString() + extension;

            // 上传文件到本地
            String filePath = localFileUtil.upload(file.getBytes(), objectName);
            log.info("文件上传成功，访问路径：{}", filePath);

            return Result.success(filePath);
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage());
        }

        return Result.error(MessageConstant.UPLOAD_FAILED);
    }
}
