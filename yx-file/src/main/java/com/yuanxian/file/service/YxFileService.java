package com.yuanxian.file.service;

import java.io.InputStream;
import java.util.concurrent.locks.ReentrantLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.file.YxFileUploadUtils;
import com.yuanxian.common.utils.file.YxMimeTypeUtils;
import com.yuanxian.common.utils.YxDateUtils;
import com.yuanxian.common.utils.uuid.YxIdUtils;
import com.yuanxian.file.config.YxMinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

/**
 * MinIO 服务端中转上传：后端校验后写入，返回 {url, fileName}
 *
 * 业务侧一行调用：fileService.upload(file)
 *
 * @author yuanxian
 */
@Service
@ConditionalOnProperty(prefix = "yuanxian.minio", name = "enabled", havingValue = "true")
public class YxFileService
{
    private static final Logger log = LoggerFactory.getLogger(YxFileService.class);

    /** 上传目录前缀 */
    private static final String PREFIX = "upload";

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private YxMinioProperties properties;

    private final ReentrantLock bucketLock = new ReentrantLock();

    private volatile boolean bucketReady = false;

    /**
     * 上传到 upload/yyyy/MM/dd/
     */
    public YxUploadResult upload(MultipartFile file)
    {
        return upload(file, null);
    }

    /**
     * 上传到指定子目录（如 avatar）；subDir 为空则按日期目录
     */
    public YxUploadResult upload(MultipartFile file, String subDir)
    {
        if (file == null || file.isEmpty())
        {
            throw new YxServiceException("上传文件不能为空");
        }
        String original = file.getOriginalFilename();
        String extension = YxFileUploadUtils.getExtension(file);
        int dot = original == null ? -1 : original.lastIndexOf('.');
        String baseName = dot > 0 ? original.substring(0, dot) : YxIdUtils.fastUUID();
        String objectName = buildObjectName(subDir, baseName, extension);
        try (InputStream in = file.getInputStream())
        {
            ensureBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucketName())
                    .object(objectName)
                    .stream(in, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        }
        catch (Exception e)
        {
            log.error("minio upload failed: {}", e.getMessage(), e);
            throw new YxServiceException("上传文件失败：" + e.getMessage());
        }
        String external = properties.getExternalEndpoint().isEmpty() ? properties.getEndpoint() : properties.getExternalEndpoint();
        String url = trimSlash(external) + "/" + properties.getBucketName() + "/" + objectName;
        return new YxUploadResult(url, objectName, original, file.getSize());
    }

    private String buildObjectName(String subDir, String baseName, String extension)
    {
        String dir = (subDir == null || subDir.isBlank()) ? YxDateUtils.datePath() : trimSlash(subDir);
        String name = baseName + "_" + YxIdUtils.fastUUID();
        return PREFIX + "/" + dir + "/" + name + "." + extension;
    }

    private void ensureBucket() throws Exception
    {
        if (bucketReady)
        {
            return;
        }
        bucketLock.lock();
        try
        {
            if (!bucketReady)
            {
                String bucket = properties.getBucketName();
                boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
                if (!exists)
                {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                    log.info("minio bucket created: {}", bucket);
                }
                bucketReady = true;
            }
        }
        finally
        {
            bucketLock.unlock();
        }
    }

    private static String trimSlash(String s)
    {
        String t = s;
        while (t.endsWith("/"))
        {
            t = t.substring(0, t.length() - 1);
        }
        while (t.startsWith("/"))
        {
            t = t.substring(1);
        }
        return t;
    }
}
