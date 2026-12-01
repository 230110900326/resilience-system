package com.resilience.service;

import com.resilience.common.PageResult;
import com.resilience.dto.ResetPasswordDTO;
import com.resilience.dto.UserCreateDTO;
import com.resilience.dto.UserUpdateDTO;
import com.resilience.vo.LoginVO;

/** 用户与角色管理（系统管理员） */
public interface UserAdminService {

    PageResult<LoginVO.UserVO> page(String keyword, String role, long page, long size);

    /** 用户详情 */
    LoginVO.UserVO getById(Long id);

    LoginVO.UserVO create(UserCreateDTO dto);

    LoginVO.UserVO update(Long id, UserUpdateDTO dto);

    /** 软删除用户 */
    void delete(Long id);

    void resetPassword(Long id, ResetPasswordDTO dto);
}
