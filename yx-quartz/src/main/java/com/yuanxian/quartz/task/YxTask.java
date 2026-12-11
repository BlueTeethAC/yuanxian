package com.yuanxian.quartz.task;

import org.springframework.stereotype.Component;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * 定时任务调度测试
 * 
 * @author yuanxian
 */
@Component("yxTask")
public class YxTask
{
    public void ryMultipleParams(String s, Boolean b, Long l, Double d, Integer i)
    {
        System.out.println(YxStringUtils.format("执行多参方法： 字符串类型{}，布尔类型{}，长整型{}，浮点型{}，整形{}", s, b, l, d, i));
    }

    public void ryParams(String params)
    {
        System.out.println("执行有参方法：" + params);
    }

    public void ryNoParams()
    {
        System.out.println("执行无参方法");
    }
}
