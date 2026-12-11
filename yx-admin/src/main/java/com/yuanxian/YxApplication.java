package com.yuanxian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class YxApplication {
    public static void main(String[] args) {
        SpringApplication.run(YxApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  愿现启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
