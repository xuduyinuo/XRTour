package com.xrtour.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;

public interface UploadService {
    String uploadImage(MultipartFile file);

    void markPersistent(Collection<String> urls);

    void markPersistent(String urls);

    void releaseTemp(Collection<String> urls);

    void cleanupExpiredTempFiles();
}
