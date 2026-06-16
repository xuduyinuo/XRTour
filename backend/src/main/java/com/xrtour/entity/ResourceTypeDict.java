package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_resource_type")
public class ResourceTypeDict extends BaseEntity {
    private String name;
    private String code;
    private Integer sort;
    private Integer status;
    private String remark;
}
