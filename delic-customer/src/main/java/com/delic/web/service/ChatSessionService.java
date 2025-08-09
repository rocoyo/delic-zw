package com.delic.web.service;

import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.entity.ChatSession;
import com.delic.web.mapper.ChatMessageMapper;
import com.delic.web.mapper.ChatSessionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * api-客户命盘数据表Service业务层处理
 *
 * @author delic
 * @date 2025-05-17
 */
@Service
public class ChatSessionService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;
    @Autowired
    private ChatMessageMapper chatMessageMapper;

    /**
     * 查询
     */
    public ChatSession selectInfoById(Long id) {
        return chatSessionMapper.selectInfoById(id);
    }

    /**
     * 列表
     */

    public List<ChatSession> selectList(Long customerId) {
        return chatSessionMapper.selectList(customerId);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public int deleteByIds(Long customerId, List<Long> ids) {
        int res = chatSessionMapper.deleteByIds(ids);
        if (res > 0) {
            res = chatMessageMapper.deleteBySessionIds( ids);
        }
        return res;
    }

    /**
     * 删除
     */
    public int deleteByCustomerId(Long customerId) {
        return chatSessionMapper.deleteByCustomerId(customerId);
    }

}
