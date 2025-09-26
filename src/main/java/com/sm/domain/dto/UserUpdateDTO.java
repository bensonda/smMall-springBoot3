package com.sm.domain.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private Long id;
    private String username;
    private String phone;
    private String oldPass;
    private String newPass;
}