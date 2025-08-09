package com.delic.web.service;

import com.delic.web.domain.entity.ChatMessage;
import com.delic.web.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * api-客户命盘数据表Service业务层处理
 *
 * @author delic
 * @date 2025-05-17
 */
@Service
public class ChatMessageService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;


    /**
     * 列表
     */
    public List<ChatMessage> selectList(Long customerId, Long sessionId) {
        return chatMessageMapper.selectList(sessionId);
    }

    /**
     * 删除
     */
    public int deleteById(Long id) {
        return chatMessageMapper.deleteById(id);
    }

    /**
     * 删除
     */
    public int deleteBySessionIds(List<Long> sessionIds) {
        return chatMessageMapper.deleteBySessionIds(sessionIds);
    }

}
