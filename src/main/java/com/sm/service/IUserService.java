package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.domain.dto.LoginFormDTO;
import com.sm.domain.dto.RegisterDTO;
import com.sm.domain.dto.UserUpdateDTO;
import com.sm.domain.po.User;
import com.sm.domain.vo.UserConVo;
import com.sm.domain.vo.UserLoginVO;
import com.sm.domain.vo.UserVo;


/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author 虎哥
 * @since 2023-05-05
 */
public interface IUserService extends IService<User> {

    UserLoginVO login(LoginFormDTO loginFormDTO);

    void deductMoney(String pw, Integer totalFee);

    UserLoginVO loginAdmin(LoginFormDTO loginFormDTO);

    boolean updateUserInfo(UserUpdateDTO dto);

    boolean register(RegisterDTO registerDTO);

    boolean AdminUpdate(UserConVo user);

    boolean AdminAdd(UserConVo user);

    boolean AdminRemove(Long id);

    UserVo info(Long id);
}
