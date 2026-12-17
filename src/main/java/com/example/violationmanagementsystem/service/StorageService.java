package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.enums.SourceCode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public interface StorageService {

//    public record ImageRef(String bucket, String key)

    String createStagingKey(String sourceCode);
    String createViolationsKey(String sourceCode);

    // setting
    String upload(String imageKey, MultipartFile image, Long size, String contentType) throws IOException;

    boolean exists(String imageKey);

    // Updating
    String promote(String imageKey);

    // Getting
    InputStream download(String imageKey);

    boolean delete(String imageKey);

    boolean isStagingKey(String imageKey);

    boolean isSameSourceKey(String imageKey, SourceCode sourceCode);

}
