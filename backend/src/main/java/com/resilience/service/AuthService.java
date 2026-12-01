package com.resilience.service;

import com.resilience.dto.LoginDTO;
import com.resilience.dto.PasswordChangeDTO;
import com.resilience.dto.RegisterDTO;
import com.resilience.vo.LoginVO;

/** 认证：学生注册、登录、当前用户、修改密码 */
public interface AuthService {

    LoginVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    LoginVO.UserVO me(Long userId);

    void changePassword(Long userId, PasswordChangeDTO dto);
}
