package com.lottery.admin.storage;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import io.minio.MinioClient;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.InputStream;

@Service
public class MinioStorageService implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(MinioStorageService.class);
    private final MinioClient client;
    private final String bucket;
    public MinioStorageService(@Value("${app.storage.minio-internal-endpoint:${app.storage.minio-endpoint:http://localhost:9000}}") String endpoint,
                               @Value("${app.storage.access-key}") String accessKey,
                               @Value("${app.storage.secret-key}") String secretKey,
                               @Value("${app.storage.bucket:lottery-admin-demo}") String bucket) {
        this.client = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
        this.bucket = bucket;
    }
    private void ensureBucket() {
        try {
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        } catch (Exception e) { throw new BusinessException(ErrorCode.STORAGE_UPLOAD_FAILED, "模拟凭证存储暂时不可用"); }
    }
    @Override public void putObject(String key, InputStream input, long size, String contentType) {
        ensureBucket();
        try { client.putObject(PutObjectArgs.builder().bucket(bucket).object(key).stream(input, size, -1).contentType(contentType).build()); }
        catch (Exception e) { throw new BusinessException(ErrorCode.STORAGE_UPLOAD_FAILED, "模拟凭证上传失败"); }
    }
    @Override public void deleteObject(String key) {
        try { client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build()); }
        catch (Exception e) { log.error("Unable to clean storage object key={}", key, e); throw new BusinessException(ErrorCode.STORAGE_DELETE_FAILED, "模拟凭证清理失败"); }
    }
    @Override public InputStream getObject(String key) {
        try { return client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build()); }
        catch (Exception e) { log.error("Unable to read storage object", e); throw new BusinessException(ErrorCode.STORAGE_URL_GENERATION_FAILED, "模拟凭证读取失败"); }
    }
}
