package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.domain.po.Admin;

public interface IAdminService extends IService<Admin> {
    boolean checkAdminByUserId(Long id);
}
