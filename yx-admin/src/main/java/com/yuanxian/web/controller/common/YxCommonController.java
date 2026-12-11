package com.yuanxian.web.controller.common;

import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.file.service.YxFileService;
import com.yuanxian.file.service.YxUploadResult;
import com.yuanxian.common.utils.file.YxFileUtils;
import com.yuanxian.framework.config.YxServerConfig;

/**
 * 通用请求处理
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/common")
public class YxCommonController
{
    private static final Logger log = LoggerFactory.getLogger(YxCommonController.class);

    @Autowired
    private YxServerConfig serverConfig;

    @Autowired
    private ObjectProvider<YxFileService> fileServiceProvider;

    private static final String FILE_DELIMETER = ",";

    /**
     * 通用下载请求
     * 
     * @param fileName 文件名称
     * @param delete 是否删除
     */
    @GetMapping("/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response, HttpServletRequest request)
    {
        try
        {
            if (!YxFileUtils.checkAllowDownload(fileName))
            {
                throw new Exception(YxStringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = YxYuanxianConfig.getDownloadPath() + fileName;

            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            YxFileUtils.setAttachmentResponseHeader(response, realFileName);
            YxFileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete)
            {
                YxFileUtils.deleteFile(filePath);
            }
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用上传请求（单个）—— MinIO 服务端中转，返回 {url, fileName}
     */
    @PostMapping("/upload")
    public YxAjaxResult uploadFile(MultipartFile file)
    {
        try
        {
            YxUploadResult result = fileService().upload(file);
            YxAjaxResult ajax = YxAjaxResult.success();
            ajax.put("url", result.getUrl());
            ajax.put("fileName", result.getFileName());
            ajax.put("originalFilename", result.getOriginalName());
            return ajax;
        }
        catch (Exception e)
        {
            return YxAjaxResult.error(e.getMessage());
        }
    }

    /**
     * 通用上传请求（多个）
     */
    @PostMapping("/uploads")
    public YxAjaxResult uploadFiles(List<MultipartFile> files)
    {
        try
        {
            List<String> urls = new ArrayList<String>();
            List<String> fileNames = new ArrayList<String>();
            List<String> originalFilenames = new ArrayList<String>();
            for (MultipartFile file : files)
            {
                YxUploadResult result = fileService().upload(file);
                urls.add(result.getUrl());
                fileNames.add(result.getFileName());
                originalFilenames.add(result.getOriginalName());
            }
            YxAjaxResult ajax = YxAjaxResult.success();
            ajax.put("urls", YxStringUtils.join(urls, FILE_DELIMETER));
            ajax.put("fileNames", YxStringUtils.join(fileNames, FILE_DELIMETER));
            ajax.put("originalFilenames", YxStringUtils.join(originalFilenames, FILE_DELIMETER));
            return ajax;
        }
        catch (Exception e)
        {
            return YxAjaxResult.error(e.getMessage());
        }
    }

    /** MinIO 未启用时给出明确提示 */
    private YxFileService fileService()
    {
        YxFileService service = fileServiceProvider.getIfAvailable();
        if (service == null)
        {
            throw new YxServiceException("文件上传未启用（yuanxian.minio.enabled=false）");
        }
        return service;
    }

    /**
     * 本地资源通用下载
     */
    @GetMapping("/download/resource")
    public void resourceDownload(String resource, HttpServletRequest request, HttpServletResponse response)
            throws Exception
    {
        try
        {
            if (!YxFileUtils.checkAllowDownload(resource))
            {
                throw new Exception(YxStringUtils.format("资源文件({})非法，不允许下载。 ", resource));
            }
            // 本地资源路径
            String localPath = YxYuanxianConfig.getProfile();
            // 数据库资源地址
            String downloadPath = localPath + YxStringUtils.substringAfter(resource, YxConstants.RESOURCE_PREFIX);
            // 下载名称
            String downloadName = YxStringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            YxFileUtils.setAttachmentResponseHeader(response, downloadName);
            YxFileUtils.writeBytes(downloadPath, response.getOutputStream());
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }
}
