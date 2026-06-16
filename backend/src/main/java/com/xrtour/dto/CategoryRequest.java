package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank
    private String name;
    private String code;
    private Integer sort;
    private Integer status;
    private String remark;
}
