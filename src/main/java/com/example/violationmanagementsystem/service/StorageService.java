package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.enums.SourceCode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public interface StorageService {

    public String createStagingKey(String sourceCode);
    public String createViolationsKey(String sourceCode);

    // setting
    public String upload(String imageKey, MultipartFile image, Long size, String contentType) throws IOException;

    public boolean exists(String imageKey);

    // Updating
    public String promote(String imageKey);

    // Getting
    public InputStream download(String imageKey);

    public boolean delete(String imageKey);

    public boolean isStagingKey(String imageKey);

    public boolean isSameSourceKey(String imageKey, SourceCode sourceCode);

}
