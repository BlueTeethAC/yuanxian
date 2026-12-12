package com.yuanxian.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.yuanxian.ai.domain.YxAiMessage;

/**
 * AI 会话消息 数据层
 *
 * @author yuanxian
 */
public interface YxAiMessageMapper
{
    /**
     * 查询会话内的消息（按先后顺序）
     */
    public List<YxAiMessage> selectMessageList(Long conversationId);

    /**
     * 新增消息
     */
    public int insertMessage(YxAiMessage yxAiMessage);

    /**
     * 修改消息内容
     */
    public int updateMessageContent(YxAiMessage yxAiMessage);

    /**
     * 删除会话内最后一条指定角色的消息
     */
    public int deleteLastMessage(@Param("conversationId") Long conversationId, @Param("role") String role);

    /**
     * 删除会话的全部消息
     */
    public int deleteMessageByConversationIds(@Param("conversationIds") Long[] conversationIds);
}
