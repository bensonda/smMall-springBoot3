package com.sm.domain.vo;

import com.sm.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class UserConVo {
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码，加密存储
     */
    private String password;

    /**
     * 注册手机号
     */
    private String phone;

    private boolean isAdmin;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    private UserStatus status;

    /**
     * 账户余额
     */

    private Integer balance;
    public void setIsAdmin(boolean b){
        this.isAdmin = b;
    }
}
