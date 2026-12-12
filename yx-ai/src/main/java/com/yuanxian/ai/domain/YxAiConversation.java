package com.yuanxian.ai.domain;

import java.util.ArrayList;
import java.util.List;
import com.yuanxian.common.core.domain.YxBaseEntity;

/**
 * AI 会话表 yx_ai_conversation
 *
 * @author yuanxian
 */
public class YxAiConversation extends YxBaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 会话主键 */
    private Long conversationId;

    /** 会话名称 */
    private String conversationName;

    /** 所属用户 */
    private Long userId;

    /** 使用的 AI 配置 */
    private Long configId;

    /** 使用的模型名称 */
    private String modelName;

    /** 会话内的消息（查询详情时带入） */
    private List<YxAiMessage> messages = new ArrayList<YxAiMessage>();

    public Long getConversationId()
    {
        return conversationId;
    }

    public void setConversationId(Long conversationId)
    {
        this.conversationId = conversationId;
    }

    public String getConversationName()
    {
        return conversationName;
    }

    public void setConversationName(String conversationName)
    {
        this.conversationName = conversationName;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getConfigId()
    {
        return configId;
    }

    public void setConfigId(Long configId)
    {
        this.configId = configId;
    }

    public String getModelName()
    {
        return modelName;
    }

    public void setModelName(String modelName)
    {
        this.modelName = modelName;
    }

    public List<YxAiMessage> getMessages()
    {
        return messages;
    }

    public void setMessages(List<YxAiMessage> messages)
    {
        this.messages = messages;
    }
}
