package com.yuanxian.common.core.domain;

import java.util.HashMap;
import com.yuanxian.common.constant.YxHttpStatus;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * 操作消息提醒
 * 
 * @author yuanxian
 */
public class YxAjaxResult extends HashMap<String, Object>
{
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    public static final String CODE_TAG = "code";

    /** 返回内容 */
    public static final String MSG_TAG = "msg";

    /** 数据对象 */
    public static final String DATA_TAG = "data";

    /**
     * 初始化一个新创建的 YxAjaxResult 对象，使其表示一个空消息。
     */
    public YxAjaxResult()
    {
    }

    /**
     * 初始化一个新创建的 YxAjaxResult 对象
     * 
     * @param code 状态码
     * @param msg 返回内容
     */
    public YxAjaxResult(int code, String msg)
    {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
    }

    /**
     * 初始化一个新创建的 YxAjaxResult 对象
     * 
     * @param code 状态码
     * @param msg 返回内容
     * @param data 数据对象
     */
    public YxAjaxResult(int code, String msg, Object data)
    {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
        if (YxStringUtils.isNotNull(data))
        {
            super.put(DATA_TAG, data);
        }
    }

    /**
     * 返回成功消息
     * 
     * @return 成功消息
     */
    public static YxAjaxResult success()
    {
        return YxAjaxResult.success("操作成功");
    }

    /**
     * 返回成功数据
     * 
     * @return 成功消息
     */
    public static YxAjaxResult success(Object data)
    {
        return YxAjaxResult.success("操作成功", data);
    }

    /**
     * 返回成功消息
     * 
     * @param msg 返回内容
     * @return 成功消息
     */
    public static YxAjaxResult success(String msg)
    {
        return YxAjaxResult.success(msg, null);
    }

    /**
     * 返回成功消息
     * 
     * @param msg 返回内容
     * @param data 数据对象
     * @return 成功消息
     */
    public static YxAjaxResult success(String msg, Object data)
    {
        return new YxAjaxResult(YxHttpStatus.SUCCESS, msg, data);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static YxAjaxResult warn(String msg)
    {
        return YxAjaxResult.warn(msg, null);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @param data 数据对象
     * @return 警告消息
     */
    public static YxAjaxResult warn(String msg, Object data)
    {
        return new YxAjaxResult(YxHttpStatus.WARN, msg, data);
    }

    /**
     * 返回错误消息
     * 
     * @return 错误消息
     */
    public static YxAjaxResult error()
    {
        return YxAjaxResult.error("操作失败");
    }

    /**
     * 返回错误消息
     * 
     * @param msg 返回内容
     * @return 错误消息
     */
    public static YxAjaxResult error(String msg)
    {
        return YxAjaxResult.error(msg, null);
    }

    /**
     * 返回错误消息
     * 
     * @param msg 返回内容
     * @param data 数据对象
     * @return 错误消息
     */
    public static YxAjaxResult error(String msg, Object data)
    {
        return new YxAjaxResult(YxHttpStatus.ERROR, msg, data);
    }

    /**
     * 返回错误消息
     * 
     * @param code 状态码
     * @param msg 返回内容
     * @return 错误消息
     */
    public static YxAjaxResult error(int code, String msg)
    {
        return new YxAjaxResult(code, msg, null);
    }

    /**
     * 方便链式调用
     *
     * @param key 键
     * @param value 值
     * @return 数据对象
     */
    @Override
    public YxAjaxResult put(String key, Object value)
    {
        super.put(key, value);
        return this;
    }
}
