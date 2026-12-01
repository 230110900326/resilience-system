package com.resilience.controller;

import com.resilience.common.Result;
import com.resilience.dto.LoginDTO;
import com.resilience.dto.PasswordChangeDTO;
import com.resilience.dto.RegisterDTO;
import com.resilience.security.CurrentUser;
import com.resilience.service.AuthService;
import com.resilience.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 认证接口（公开）：注册仅学生 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 学生注册 {username,password,realName,email?} */
    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody @Valid RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    /** 登录 {username,password} → {token,user} */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    /** 当前用户 */
    @GetMapping("/me")
    public Result<LoginVO.UserVO> me() {
        return Result.ok(authService.me(CurrentUser.id()));
    }

    /** 修改密码 {oldPassword,newPassword} */
    @PutMapping("/password")
    public Result<Void> password(@RequestBody @Valid PasswordChangeDTO dto) {
        authService.changePassword(CurrentUser.id(), dto);
        return Result.ok();
    }
}
