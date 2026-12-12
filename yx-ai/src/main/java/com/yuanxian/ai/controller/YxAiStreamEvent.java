package com.yuanxian.ai.controller;

/**
 * 流式对话输出的一条事件（转成 SSE 后：event 为事件名，data 为内容）
 *
 * @author yuanxian
 */
public class YxAiStreamEvent
{
    /** 事件名 */
    private final String name;

    /** 内容 */
    private final String data;

    private YxAiStreamEvent(String name, String data)
    {
        this.name = name;
        this.data = data;
    }

    /** 增量文本 */
    public static YxAiStreamEvent message(String text)
    {
        return new YxAiStreamEvent("message", text);
    }

    /** 会话信息（JSON） */
    public static YxAiStreamEvent meta(String json)
    {
        return new YxAiStreamEvent("meta", json);
    }

    public String getName()
    {
        return name;
    }

    public String getData()
    {
        return data;
    }
}
