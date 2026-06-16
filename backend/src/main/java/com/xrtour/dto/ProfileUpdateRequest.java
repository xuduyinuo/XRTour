package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProfileUpdateRequest {
    @NotBlank
    private String username;
    private String nickname;
    private String avatar;
}
