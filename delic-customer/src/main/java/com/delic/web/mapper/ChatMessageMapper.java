package com.delic.web.mapper;


import com.delic.web.domain.entity.ChatMessage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * api-聊天会话表
 *
 * @author delic
 * @date 2025-05-17
 */
public interface ChatMessageMapper {
    /**
     * 详情
     */
    public ChatMessage selectInfoByCustomerId(Long customerId);

    /**
     * 列表
     */
    public List<ChatMessage> selectList( @Param("sessionId") Long sessionId);

    /**
     * 新增
     */
    public int insertChatMessage(ChatMessage customer);

    /**
     * 修改
     */
    public int updateChatMessage(ChatMessage customer);

    /**
     * 删除
     */
    public int deleteBySessionIds( @Param("sessionIds") List<Long> sessionIds);

    /**
     * 批量删除
     */
    public int deleteById(Long id);

}
