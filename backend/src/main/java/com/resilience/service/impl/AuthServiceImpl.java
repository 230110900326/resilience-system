package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.common.BusinessException;
import com.resilience.dto.LoginDTO;
import com.resilience.dto.PasswordChangeDTO;
import com.resilience.dto.RegisterDTO;
import com.resilience.entity.SysUser;
import com.resilience.mapper.SysUserMapper;
import com.resilience.security.JwtUtil;
import com.resilience.service.AuthService;
import com.resilience.service.LogService;
import com.resilience.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LogService logService;

    @Override
    public LoginVO register(RegisterDTO dto) {
        // 注册仅开放学生角色，其余 4 类角色由系统管理员创建
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setRole("STUDENT");
        user.setStatus(1);
        user.setDeleted(0);
        sysUserMapper.insert(user);
        logService.record("REGISTER", "学生注册：" + user.getUsername());
        return buildLoginVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        logService.record("LOGIN", "用户登录：" + user.getUsername());
        return buildLoginVO(user);
    }

    @Override
    public LoginVO.UserVO me(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return LoginVO.UserVO.from(user);
    }

    @Override
    public void changePassword(Long userId, PasswordChangeDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);
        logService.record("CHANGE_PASSWORD", "用户修改密码：" + user.getUsername());
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(user.getId(), user.getUsername(), user.getRole()));
        vo.setUser(LoginVO.UserVO.from(user));
        return vo;
    }
}
