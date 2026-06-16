package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResourceTypeRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String code;
    private Integer sort;
    private Integer status;
    private String remark;
}
