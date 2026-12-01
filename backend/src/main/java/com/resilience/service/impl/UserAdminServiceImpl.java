package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.BusinessException;
import com.resilience.common.PageResult;
import com.resilience.dto.ResetPasswordDTO;
import com.resilience.dto.UserCreateDTO;
import com.resilience.dto.UserUpdateDTO;
import com.resilience.entity.SysUser;
import com.resilience.mapper.SysUserMapper;
import com.resilience.security.CurrentUser;
import com.resilience.service.LogService;
import com.resilience.service.UserAdminService;
import com.resilience.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

/** 用户与角色管理实现（系统管理员）：列表/搜索/新建/编辑/重置密码/软删除 */
@Service
@RequiredArgsConstructor
public class UserAdminServiceImpl implements UserAdminService {

    private static final Set<String> VALID_ROLES =
            Set.of("STUDENT", "COUNSELOR", "PSY_TEACHER", "CONTENT_ADMIN", "SYS_ADMIN");

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final LogService logService;

    @Override
    public PageResult<LoginVO.UserVO> page(String keyword, String role, long page, long size) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = sysUserMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords().stream().map(LoginVO.UserVO::from).toList(),
                result.getTotal(), page, size);
    }

    @Override
    public LoginVO.UserVO getById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return LoginVO.UserVO.from(user);
    }

    @Override
    public LoginVO.UserVO create(UserCreateDTO dto) {
        checkRole(dto.getRole());
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        user.setDeleted(0);
        sysUserMapper.insert(user);
        logService.record("USER_CREATE", "新建用户：" + user.getUsername() + "（角色 " + user.getRole() + "）");
        return LoginVO.UserVO.from(user);
    }

    @Override
    public LoginVO.UserVO update(Long id, UserUpdateDTO dto) {
        checkRole(dto.getRole());
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 不允许把自己禁用或降权，避免管理员自锁
        if (user.getId().equals(CurrentUser.id())
                && (!user.getRole().equals(dto.getRole()) || dto.getStatus() == 0)) {
            throw new BusinessException("不能修改自己的角色或禁用自己的账号");
        }
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        sysUserMapper.updateById(user);
        logService.record("USER_UPDATE", "编辑用户：" + user.getUsername()
                + "（角色 " + user.getRole() + "，状态 " + user.getStatus() + "）");
        return LoginVO.UserVO.from(user);
    }

    @Override
    public void delete(Long id) {
        if (id.equals(CurrentUser.id())) {
            throw new BusinessException("不能删除自己的账号");
        }
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        sysUserMapper.deleteById(id); // @TableLogic 软删除
        logService.record("USER_DELETE", "删除（软删）用户：" + user.getUsername());
    }

    @Override
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);
        logService.record("USER_RESET_PASSWORD", "重置用户密码：" + user.getUsername());
    }

    private void checkRole(String role) {
        if (!VALID_ROLES.contains(role)) {
            throw new BusinessException("角色不合法，允许值：STUDENT/COUNSELOR/PSY_TEACHER/CONTENT_ADMIN/SYS_ADMIN");
        }
    }
}
