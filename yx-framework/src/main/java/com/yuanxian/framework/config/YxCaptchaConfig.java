package com.yuanxian.framework.config;

import java.util.Properties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.code.kaptcha.Producer;
import com.google.code.kaptcha.util.Config;

/**
 * 验证码配置
 *
 * @author yuanxian
 */
@Configuration
public class YxCaptchaConfig
{
    @Bean(name = "captchaProducer")
    public Producer captchaProducer()
    {
        return buildProducer();
    }

    @Bean(name = "captchaProducerMath")
    public Producer captchaProducerMath()
    {
        return buildProducer();
    }

    private Producer buildProducer()
    {
        Properties properties = new Properties();
        // 验证码个数
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        // 字体
        properties.setProperty("kaptcha.textproducer.font.names", "Arial,Courier");
        // 字体颜色
        properties.setProperty("kaptcha.textproducer.font.color", "black");
        // 图片宽度
        properties.setProperty("kaptcha.image.width", "160");
        // 图片高度
        properties.setProperty("kaptcha.image.height", "60");
        // 文本实现类（算式 / 字符由该类决定）
        properties.setProperty("kaptcha.textproducer.impl", "com.yuanxian.framework.config.YxKaptchaTextCreator");
        // 背景实现类
        properties.setProperty("kaptcha.background.impl", "com.google.code.kaptcha.impl.DefaultBackground");
        // 文字渲染器
        properties.setProperty("kaptcha.word.impl", "com.google.code.kaptcha.text.impl.DefaultWordRenderer");
        // 噪点实现类
        properties.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.DefaultNoise");
        // 图片效果：水纹
        properties.setProperty("kaptcha.obscurificator.impl", "com.google.code.kaptcha.impl.WaterRipple");
        Config config = new Config(properties);
        return config.getProducerImpl();
    }
}
