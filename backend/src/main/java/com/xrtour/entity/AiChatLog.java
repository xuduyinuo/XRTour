package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_ai_chat_log")
public class AiChatLog extends BaseEntity {
    private String sessionId;
    private String question;
    private String answer;
    private String matchedItemIds;
    private String sourceSnapshot;
    private String ip;
    private Long userId;
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String recordJson;
}
