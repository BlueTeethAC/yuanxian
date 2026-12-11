package com.yuanxian.web.controller.common;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import jakarta.annotation.Resource;
import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.google.code.kaptcha.Producer;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.utils.sign.YxBase64;
import com.yuanxian.common.utils.uuid.YxIdUtils;
import com.yuanxian.system.service.IYxConfigService;

/**
 * 验证码操作处理
 * 
 * @author yuanxian
 */
@RestController
public class YxCaptchaController
{
    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Autowired
    private YxRedisCache redisCache;
    
    @Autowired
    private IYxConfigService configService;
    /**
     * 生成验证码
     */
    @GetMapping("/captchaImage")
    public YxAjaxResult getCode(HttpServletResponse response) throws IOException
    {
        YxAjaxResult ajax = YxAjaxResult.success();
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        ajax.put("captchaEnabled", captchaEnabled);
        if (!captchaEnabled)
        {
            return ajax;
        }

        // 保存验证码信息
        String uuid = YxIdUtils.simpleUUID();
        String verifyKey = YxCacheConstants.CAPTCHA_CODE_KEY + uuid;

        String capStr = null, code = null;
        BufferedImage image = null;

        // 生成验证码
        String captchaType = YxYuanxianConfig.getCaptchaType();
        if ("math".equals(captchaType))
        {
            String capText = captchaProducerMath.createText();
            capStr = capText.substring(0, capText.lastIndexOf("@"));
            code = capText.substring(capText.lastIndexOf("@") + 1);
            image = captchaProducerMath.createImage(capStr);
        }
        else if ("char".equals(captchaType))
        {
            capStr = code = captchaProducer.createText();
            image = captchaProducer.createImage(capStr);
        }

        redisCache.setCacheObject(verifyKey, code, YxConstants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        // 转换流信息写出
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        try
        {
            ImageIO.write(image, "jpg", os);
        }
        catch (IOException e)
        {
            return YxAjaxResult.error(e.getMessage());
        }

        ajax.put("uuid", uuid);
        ajax.put("img", YxBase64.encode(os.toByteArray()));
        return ajax;
    }
}
