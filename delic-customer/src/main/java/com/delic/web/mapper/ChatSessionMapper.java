package com.delic.web.mapper;


import com.delic.web.domain.entity.ChatSession;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * api-聊天会话表
 *
 * @author delic
 * @date 2025-05-17
 */
public interface ChatSessionMapper {
    /**
     * 详情
     */
    public ChatSession selectInfoById(Long customerId);

    /**
     * 列表
     */
    public List<ChatSession> selectList(Long customerId);

    /**
     * 新增
     */
    public int insertChatSession(ChatSession customer);

    /**
     * 修改
     */
    public int updateChatSession(ChatSession customer);

    /**
     * 删除
     */
    public int deleteByCustomerId(Long customerId);

    /**
     * 批量删除
     */
    public int deleteByIds(@Param("list") List<Long> ids);

}
