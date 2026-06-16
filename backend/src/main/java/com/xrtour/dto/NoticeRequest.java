package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoticeRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String content;
    private Integer sort;
    private Integer status;
}
