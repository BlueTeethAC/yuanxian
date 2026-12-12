package com.yuanxian.ai.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.ai.domain.YxAiChatBody;
import com.yuanxian.ai.domain.YxAiConversation;
import com.yuanxian.ai.service.YxAiConversationService;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * AI 会话 信息操作处理
 *
 * @author yuanxian
 */
@RestController
@RequestMapping("/ai/conversation")
public class YxAiConversationController extends YxBaseController
{
    @Autowired
    private YxAiConversationService conversationService;

    /**
     * 获取当前用户的会话列表
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @GetMapping("/list")
    public YxAjaxResult list()
    {
        List<YxAiConversation> list = conversationService.selectConversations(getUserId());
        return success(list);
    }

    /**
     * 获取会话详情（含消息）
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @GetMapping(value = "/{conversationId}")
    public YxAjaxResult getInfo(@PathVariable Long conversationId)
    {
        return success(conversationService.selectConversation(conversationId, getUserId()));
    }

    /**
     * 新建会话
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PostMapping
    public YxAjaxResult add(@RequestBody YxAiConversation yxAiConversation)
    {
        return success(conversationService.createConversation(yxAiConversation, getUserId()));
    }

    /**
     * 重命名会话
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PutMapping
    public YxAjaxResult edit(@RequestBody YxAiConversation yxAiConversation)
    {
        if (yxAiConversation.getConversationId() == null || YxStringUtils.isEmpty(yxAiConversation.getConversationName()))
        {
            return error("会话名称不能为空");
        }
        return toAjax(conversationService.renameConversation(yxAiConversation, getUserId()));
    }

    /**
     * 删除会话
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @DeleteMapping("/{conversationIds}")
    public YxAjaxResult remove(@PathVariable Long[] conversationIds)
    {
        return toAjax(conversationService.deleteConversations(conversationIds, getUserId()));
    }

    /**
     * 流式对话（会话模式：消息自动落库）
     * conversationId 为空时自动新建会话；首个 SSE 事件 meta 回传会话 id
     */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter stream(@RequestBody YxAiChatBody body)
    {
        // 会话的确定（可能新建）在订阅前完成，校验失败时由全局异常处理返回带原因的 JSON
        return YxAiSseWriter.write(conversationService.stream(body, getUserId()));
    }
}
