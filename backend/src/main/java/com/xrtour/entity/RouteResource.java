package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_route_resource")
public class RouteResource extends BaseEntity {
    private Long routeId;
    private Long resourceId;
    private Integer sort;
}
