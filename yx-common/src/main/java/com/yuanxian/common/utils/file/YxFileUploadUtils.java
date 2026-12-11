package com.yuanxian.common.utils.file;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Objects;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.exception.file.YxFileNameLengthLimitExceededException;
import com.yuanxian.common.exception.file.YxFileSizeLimitExceededException;
import com.yuanxian.common.exception.file.YxInvalidExtensionException;
import com.yuanxian.common.utils.YxDateUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.uuid.YxSeq;

/**
 * 文件上传工具类
 *
 * @author yuanxian
 */
public class YxFileUploadUtils
{
    /**
     * 默认大小 50M
     */
    public static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024;

    /**
     * 默认的文件名最大长度 100
     */
    public static final int DEFAULT_FILE_NAME_LENGTH = 100;

    /**
     * 默认上传的地址
     */
    private static String defaultBaseDir = YxYuanxianConfig.getProfile();

    public static void setDefaultBaseDir(String defaultBaseDir)
    {
        YxFileUploadUtils.defaultBaseDir = defaultBaseDir;
    }

    public static String getDefaultBaseDir()
    {
        return defaultBaseDir;
    }

    /**
     * 以默认配置进行文件上传
     *
     * @param file 上传的文件
     * @return 文件名称
     * @throws Exception
     */
    public static final String upload(MultipartFile file) throws IOException
    {
        try
        {
            return upload(getDefaultBaseDir(), file, YxMimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        }
        catch (Exception e)
        {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 根据文件路径上传
     *
     * @param baseDir 相对应用的基目录
     * @param file 上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static final String upload(String baseDir, MultipartFile file) throws IOException
    {
        try
        {
            return upload(baseDir, file, YxMimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        }
        catch (Exception e)
        {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 文件上传
     *
     * @param baseDir 相对应用的基目录
     * @param file 上传的文件
     * @param allowedExtension 上传文件类型
     * @return 返回上传成功的文件名
     * @throws YxFileSizeLimitExceededException 如果超出最大大小
     * @throws YxFileNameLengthLimitExceededException 文件名太长
     * @throws IOException 比如读写文件出错时
     * @throws YxInvalidExtensionException 文件校验异常
     */
    public static final String upload(String baseDir, MultipartFile file, String[] allowedExtension)
            throws YxFileSizeLimitExceededException, IOException, YxFileNameLengthLimitExceededException,
            YxInvalidExtensionException
    {
        int fileNamelength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNamelength > YxFileUploadUtils.DEFAULT_FILE_NAME_LENGTH)
        {
            throw new YxFileNameLengthLimitExceededException(YxFileUploadUtils.DEFAULT_FILE_NAME_LENGTH);
        }

        assertAllowed(file, allowedExtension);

        String fileName = extractFilename(file);

        String absPath = getAbsoluteFile(baseDir, fileName).getAbsolutePath();
        file.transferTo(Paths.get(absPath));
        return getPathFileName(baseDir, fileName);
    }

    /**
     * 编码文件名
     */
    public static final String extractFilename(MultipartFile file)
    {
        return YxStringUtils.format("{}/{}_{}.{}", YxDateUtils.datePath(),
                FilenameUtils.getBaseName(file.getOriginalFilename()), YxSeq.getId(YxSeq.uploadSeqType), getExtension(file));
    }

    public static final File getAbsoluteFile(String uploadDir, String fileName) throws IOException
    {
        File desc = new File(uploadDir + File.separator + fileName);

        if (!desc.getParentFile().exists())
        {
            desc.getParentFile().mkdirs();
        }

        // undertow文件上传，因底层实现不同,无需创建新文件
//        if (!desc.exists())
//        {
//            if (!desc.getParentFile().exists())
//            {
//                desc.getParentFile().mkdirs();
//            }
//        }
        return desc;
    }

    public static final String getPathFileName(String uploadDir, String fileName) throws IOException
    {
        int dirLastIndex = YxYuanxianConfig.getProfile().length() + 1;
        String currentDir = YxStringUtils.substring(uploadDir, dirLastIndex);
        return YxConstants.RESOURCE_PREFIX + "/" + currentDir + "/" + fileName;
    }

    /**
     * 文件大小校验
     *
     * @param file 上传的文件
     * @return
     * @throws YxFileSizeLimitExceededException 如果超出最大大小
     * @throws YxInvalidExtensionException
     */
    public static final void assertAllowed(MultipartFile file, String[] allowedExtension)
            throws YxFileSizeLimitExceededException, YxInvalidExtensionException
    {
        long size = file.getSize();
        if (size > DEFAULT_MAX_SIZE)
        {
            throw new YxFileSizeLimitExceededException(DEFAULT_MAX_SIZE / 1024 / 1024);
        }

        String fileName = file.getOriginalFilename();
        String extension = getExtension(file);
        if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension))
        {
            if (allowedExtension == YxMimeTypeUtils.IMAGE_EXTENSION)
            {
                throw new YxInvalidExtensionException.InvalidImageExtensionException(allowedExtension, extension,
                        fileName);
            }
            else if (allowedExtension == YxMimeTypeUtils.FLASH_EXTENSION)
            {
                throw new YxInvalidExtensionException.InvalidFlashExtensionException(allowedExtension, extension,
                        fileName);
            }
            else if (allowedExtension == YxMimeTypeUtils.MEDIA_EXTENSION)
            {
                throw new YxInvalidExtensionException.InvalidMediaExtensionException(allowedExtension, extension,
                        fileName);
            }
            else if (allowedExtension == YxMimeTypeUtils.VIDEO_EXTENSION)
            {
                throw new YxInvalidExtensionException.InvalidVideoExtensionException(allowedExtension, extension,
                        fileName);
            }
            else
            {
                throw new YxInvalidExtensionException(allowedExtension, extension, fileName);
            }
        }
    }

    /**
     * 判断MIME类型是否是允许的MIME类型
     *
     * @param extension
     * @param allowedExtension
     * @return
     */
    public static final boolean isAllowedExtension(String extension, String[] allowedExtension)
    {
        for (String str : allowedExtension)
        {
            if (str.equalsIgnoreCase(extension))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件名的后缀
     *
     * @param file 表单文件
     * @return 后缀名
     */
    public static final String getExtension(MultipartFile file)
    {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        if (YxStringUtils.isEmpty(extension))
        {
            extension = YxMimeTypeUtils.getExtension(Objects.requireNonNull(file.getContentType()));
        }
        return extension;
    }
}
