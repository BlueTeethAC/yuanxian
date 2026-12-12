package com.yuanxian.ai.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yuanxian.ai.domain.YxAiChatBody;
import com.yuanxian.ai.domain.YxAiConfig;
import com.yuanxian.ai.domain.YxAiConversation;
import com.yuanxian.ai.domain.YxAiMessage;
import com.yuanxian.ai.controller.YxAiStreamEvent;
import com.yuanxian.ai.mapper.YxAiConfigMapper;
import com.yuanxian.ai.mapper.YxAiConversationMapper;
import com.yuanxian.ai.mapper.YxAiMessageMapper;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import reactor.core.publisher.Flux;

/**
 * AI 会话：会话与消息的落库，以及带会话的流式对话
 *
 * 会话按用户隔离：所有读写都带 userId 校验归属
 */
@Service
public class YxAiConversationService
{
    /** 会话名称默认取提问的前若干字 */
    private static final int NAME_MAX_LEN = 30;

    /** 多轮对话最多带入的历史条数 */
    private static final int MAX_HISTORY = 20;

    @Autowired
    private YxAiConversationMapper conversationMapper;

    @Autowired
    private YxAiMessageMapper messageMapper;

    @Autowired
    private YxAiConfigMapper configMapper;

    @Autowired
    private YxAiService aiService;

    /**
     * 查询用户的会话列表
     */
    public List<YxAiConversation> selectConversations(Long userId)
    {
        return conversationMapper.selectConversationListByUserId(userId);
    }

    /**
     * 查询会话详情（含消息）
     */
    public YxAiConversation selectConversation(Long conversationId, Long userId)
    {
        YxAiConversation conversation = owned(conversationId, userId);
        conversation.setMessages(messageMapper.selectMessageList(conversationId));
        return conversation;
    }

    /**
     * 新建空会话
     */
    public YxAiConversation createConversation(YxAiConversation conversation, Long userId)
    {
        conversation.setConversationId(null);
        conversation.setUserId(userId);
        if (YxStringUtils.isEmpty(conversation.getConversationName()))
        {
            conversation.setConversationName("新会话");
        }
        conversationMapper.insertConversation(conversation);
        return conversationMapper.selectConversationById(conversation.getConversationId(), userId);
    }

    /**
     * 重命名会话
     */
    public int renameConversation(YxAiConversation conversation, Long userId)
    {
        YxAiConversation old = owned(conversation.getConversationId(), userId);
        old.setConversationName(conversation.getConversationName());
        return conversationMapper.updateConversationName(old);
    }

    /**
     * 删除会话及其消息
     */
    @Transactional
    public int deleteConversations(Long[] conversationIds, Long userId)
    {
        // 先删除消息，再删除会话；只删除归属当前用户的会话
        int removed = 0;
        List<Long> ownedIds = new ArrayList<Long>();
        for (Long id : conversationIds)
        {
            if (conversationMapper.selectConversationById(id, userId) != null)
            {
                ownedIds.add(id);
            }
        }
        if (ownedIds.isEmpty())
        {
            return 0;
        }
        Long[] ids = ownedIds.toArray(new Long[ownedIds.size()]);
        messageMapper.deleteMessageByConversationIds(ids);
        removed = conversationMapper.deleteConversationByIds(ids, userId);
        return removed;
    }

    /**
     * 带会话的流式对话：消息自动落库，上下文取该会话的历史消息
     *
     * @param body 对话请求
     * @param userId 当前用户
     * @return 流式事件：首个为 meta（会话 id），其后为增量文本
     */
    public Flux<YxAiStreamEvent> stream(YxAiChatBody body, Long userId)
    {
        if (body == null)
        {
            throw new YxServiceException("请求内容不能为空");
        }
        // 1. 确定会话：传了 id 则校验归属；没传则新建
        YxAiConversation conversation;
        if (body.getConversationId() == null)
        {
            if (YxStringUtils.isEmpty(body.getMessage()))
            {
                throw new YxServiceException("提问内容不能为空");
            }
            YxAiConfig config = usedConfig(body.getConfigId());
            conversation = new YxAiConversation();
            conversation.setConversationName(titleOf(body.getMessage()));
            conversation.setConfigId(config.getConfigId());
            conversation.setModelName(config.getModelName());
            createConversation(conversation, userId);
            body.setConversationId(conversation.getConversationId());
        }
        else
        {
            conversation = owned(body.getConversationId(), userId);
        }

        // 2. 重新生成：去掉最后一条回答，用最近一条提问重问
        if (body.isRegenerate())
        {
            messageMapper.deleteLastMessage(conversation.getConversationId(), "assistant");
            List<YxAiMessage> lasts = messageMapper.selectMessageList(conversation.getConversationId());
            if (lasts.isEmpty() || !"user".equals(lasts.get(lasts.size() - 1).getRole()))
            {
                throw new YxServiceException("没有可重新生成的提问");
            }
            body.setMessage(lasts.get(lasts.size() - 1).getContent());
        }
        else
        {
            if (YxStringUtils.isEmpty(body.getMessage()))
            {
                throw new YxServiceException("提问内容不能为空");
            }
            // 保存提问
            YxAiMessage question = new YxAiMessage();
            question.setConversationId(conversation.getConversationId());
            question.setRole("user");
            question.setContent(body.getMessage());
            messageMapper.insertMessage(question);
        }

        // 3. 组装上下文：该会话的全部消息（含刚存入或已有的提问）
        List<YxAiMessage> all = messageMapper.selectMessageList(conversation.getConversationId());
        int from = Math.max(0, all.size() - MAX_HISTORY);
        List<YxAiChatBody.YxAiChatMessage> history = new ArrayList<YxAiChatBody.YxAiChatMessage>();
        for (YxAiMessage item : all.subList(from, all.size()))
        {
            history.add(new YxAiChatBody.YxAiChatMessage(item.getRole(), item.getContent()));
        }
        // 最后一条是本次提问，从历史中剔除，避免重复
        if (!history.isEmpty())
        {
            history.remove(history.size() - 1);
        }
        YxAiChatBody chatBody = new YxAiChatBody();
        chatBody.setMessage(body.getMessage());
        chatBody.setConfigId(body.getConfigId());
        chatBody.setHistory(history);

        // 4. 流式输出；首个事件回传会话 id，结束时把回答整体落库
        final Long conversationId = conversation.getConversationId();
        final YxAiConfig used = usedConfig(body.getConfigId());
        StringBuilder answer = new StringBuilder();
        return aiService.stream(chatBody)
                .doOnNext(answer::append)
                .map(YxAiStreamEvent::message)
                .startWith(YxAiStreamEvent.meta("{\"conversationId\":" + conversationId + "}"))
                .doFinally(signal -> saveAnswer(conversationId, answer, used));
    }

    /**
     * 保存回答并更新会话的最近使用时间
     */
    private void saveAnswer(Long conversationId, StringBuilder answer, YxAiConfig config)
    {
        if (answer.length() == 0)
        {
            return;
        }
        YxAiMessage reply = new YxAiMessage();
        reply.setConversationId(conversationId);
        reply.setRole("assistant");
        reply.setContent(answer.toString());
        messageMapper.insertMessage(reply);
        YxAiConversation touch = new YxAiConversation();
        touch.setConversationId(conversationId);
        touch.setConfigId(config.getConfigId());
        touch.setModelName(config.getModelName());
        conversationMapper.touchConversation(touch);
    }

    /**
     * 本次使用的配置（不传用默认配置）
     */
    private YxAiConfig usedConfig(Long configId)
    {
        YxAiConfig config = configId != null
                ? configMapper.selectYxAiConfigById(configId)
                : configMapper.selectDefaultConfig();
        if (config == null || "1".equals(config.getStatus()))
        {
            throw new YxServiceException("AI 配置不存在或已停用");
        }
        return config;
    }

    /**
     * 校验会话归属当前用户
     */
    private YxAiConversation owned(Long conversationId, Long userId)
    {
        YxAiConversation conversation = conversationMapper.selectConversationById(conversationId, userId);
        if (conversation == null)
        {
            throw new YxServiceException("会话不存在或无权访问");
        }
        return conversation;
    }

    /**
     * 会话名称：取提问的前若干字
     */
    private String titleOf(String message)
    {
        String text = message.replaceAll("\\s+", " ").trim();
        return text.length() > NAME_MAX_LEN ? text.substring(0, NAME_MAX_LEN) : text;
    }
}
