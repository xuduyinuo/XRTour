package com.xrtour.controller.admin;

import com.xrtour.common.Result;
import com.xrtour.service.UploadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/upload")
public class AdminUploadController {
    private final UploadService uploadService;

    public AdminUploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping("/image")
    public Result<String> image(@RequestParam("file") MultipartFile file) {
        return Result.ok(uploadService.uploadImage(file));
    }

    @PostMapping("/release")
    public Result<Void> release(@RequestBody List<String> urls) {
        uploadService.releaseTemp(urls);
        return Result.ok();
    }
}
