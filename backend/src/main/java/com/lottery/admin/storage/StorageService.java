package com.lottery.admin.storage;

import java.io.InputStream;

public interface StorageService {
    void putObject(String objectKey, InputStream input, long size, String contentType);
    void deleteObject(String objectKey);
    InputStream getObject(String objectKey);
}
