package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_notice")
public class Notice extends BaseEntity {
    private String title;
    private String content;
    private Integer sort;
    private Integer status;
}
