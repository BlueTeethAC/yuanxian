package com.yuanxian.ai.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 对话请求
 *
 * 两种用法：
 * 1. 带会话：传 conversationId（为空则自动新建会话），消息自动落库，上下文取该会话的历史消息
 * 2. 不落库：不传 conversationId，由调用方传 history，服务端只做问答（原单句 / 多轮接口）
 */
public class YxAiChatBody
{
    /** 本次提问 */
    private String message;

    /** 使用的配置（不传用默认配置） */
    private Long configId;

    /** 所属会话（为空表示新建会话） */
    private Long conversationId;

    /** 是否重新生成：为 true 时删除该会话最后一条回答后重新回答 */
    private boolean regenerate = false;

    /** 历史消息（本次提问之前的往来），按时间先后排列 */
    private List<YxAiChatMessage> history = new ArrayList<YxAiChatMessage>();

    public String getMessage()
    {
        return message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }

    public Long getConfigId()
    {
        return configId;
    }

    public void setConfigId(Long configId)
    {
        this.configId = configId;
    }

    public Long getConversationId()
    {
        return conversationId;
    }

    public void setConversationId(Long conversationId)
    {
        this.conversationId = conversationId;
    }

    public boolean isRegenerate()
    {
        return regenerate;
    }

    public void setRegenerate(boolean regenerate)
    {
        this.regenerate = regenerate;
    }

    public List<YxAiChatMessage> getHistory()
    {
        return history;
    }

    public void setHistory(List<YxAiChatMessage> history)
    {
        this.history = history;
    }

    /** 历史消息中的一条：role 为 user（提问）或 assistant（回答） */
    public static class YxAiChatMessage
    {
        private String role;
        private String content;

        public YxAiChatMessage()
        {
        }

        public YxAiChatMessage(String role, String content)
        {
            this.role = role;
            this.content = content;
        }

        public String getRole()
        {
            return role;
        }

        public void setRole(String role)
        {
            this.role = role;
        }

        public String getContent()
        {
            return content;
        }

        public void setContent(String content)
        {
            this.content = content;
        }
    }
}
