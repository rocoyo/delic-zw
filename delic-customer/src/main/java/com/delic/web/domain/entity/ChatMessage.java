package com.delic.web.domain.entity;

import com.delic.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * api-聊天会话表
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatMessage extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 所属会话ID
     */
    private Long sessionId;


    /**
     * 消息类型(QUESTION-问题,ANSWER-回答)
     */
    private String messageType;


    /**
     * 消息内容
     */
    private String content;


    /**
     * 回答时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date responseTime;

    /**
     * 消息唯一标识
     */
    private String messageId;


}
