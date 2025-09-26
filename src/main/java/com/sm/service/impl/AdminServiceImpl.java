package com.sm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.domain.po.Admin;
import com.sm.mapper.AdminMapper;
import com.sm.service.IAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl extends ServiceImpl<AdminMapper,Admin> implements IAdminService {
    @Override
    public boolean checkAdminByUserId(Long id) {
        List<Admin> list = list(new LambdaQueryWrapper<Admin>().eq(Admin::getAdminId, id));
        return list.isEmpty();
    }
}
