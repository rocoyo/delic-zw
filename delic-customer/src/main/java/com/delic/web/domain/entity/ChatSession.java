package com.delic.web.domain.entity;

import com.delic.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * api-聊天会话表
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatSession extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long customerId;


    /**
     * 会话名称
     */
    private String sessionName;


    /**
     * 首次提问内容
     */
    private String firstQuestion;


    /**
     * 会话是否关闭
     */
    private Integer isClosed;




}
