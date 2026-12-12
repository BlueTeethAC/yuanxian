package com.yuanxian.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.yuanxian.ai.domain.YxAiConversation;

/**
 * AI 会话 数据层
 *
 * @author yuanxian
 */
public interface YxAiConversationMapper
{
    /**
     * 查询用户的会话列表（按最近使用倒序）
     */
    public List<YxAiConversation> selectConversationListByUserId(Long userId);

    /**
     * 查询会话（带归属校验）
     */
    public YxAiConversation selectConversationById(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 新增会话
     */
    public int insertConversation(YxAiConversation yxAiConversation);

    /**
     * 修改会话名称
     */
    public int updateConversationName(YxAiConversation yxAiConversation);

    /**
     * 更新会话的最近使用时间与配置
     */
    public int touchConversation(YxAiConversation yxAiConversation);

    /**
     * 删除会话及其消息
     */
    public int deleteConversationByIds(@Param("conversationIds") Long[] conversationIds, @Param("userId") Long userId);
}
