package org.example.tliaswebmanagement.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.tliaswebmanagement.pojo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@Slf4j
@RestController
public class UploadController {

    private static final String UPLOAD_DIR = "D:/JavaProject/img/";

    /**
     * 上传文件 - 参数名file
     */
    @PostMapping("/upload")
    public Result upload(String username, Integer age, MultipartFile file) throws Exception {
        log.info("上传文件：{}, {}, {}", username, age, file);
        if (file == null || file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extName = originalFilename == null ? "" : originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString().replace("-", "") + extName;
        // 拼接完整的文件路径
        File targetFile = new File(UPLOAD_DIR + uniqueFileName);

        // 如果目标目录不存在，则创建它
        if (!targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }
        // 保存文件
        file.transferTo(targetFile);

        // 返回可直接访问的图片地址（由 webConfig 中的静态资源映射对外提供）
        return Result.success("/img/" + uniqueFileName);
    }
}
