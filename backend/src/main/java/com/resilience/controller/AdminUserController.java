package com.resilience.controller;

import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.dto.ResetPasswordDTO;
import com.resilience.dto.UserCreateDTO;
import com.resilience.dto.UserUpdateDTO;
import com.resilience.service.UserAdminService;
import com.resilience.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 用户管理（/api/admin/users，仅 SYS_ADMIN） */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SYS_ADMIN')")
public class AdminUserController {

    private final UserAdminService userAdminService;

    /** 用户列表/搜索/分页 ?keyword=&role=&page=&size= */
    @GetMapping
    public Result<PageResult<LoginVO.UserVO>> page(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) String role,
                                                   @RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userAdminService.page(keyword, role, page, size));
    }

    /** 用户详情 */
    @GetMapping("/{id}")
    public Result<LoginVO.UserVO> detail(@PathVariable Long id) {
        return Result.ok(userAdminService.getById(id));
    }

    /** 新建用户（其余 4 类角色由系统管理员创建） */
    @PostMapping
    public Result<LoginVO.UserVO> create(@RequestBody @Valid UserCreateDTO dto) {
        return Result.ok(userAdminService.create(dto));
    }

    /** 编辑用户角色/状态 */
    @PutMapping("/{id}")
    public Result<LoginVO.UserVO> update(@PathVariable Long id, @RequestBody @Valid UserUpdateDTO dto) {
        return Result.ok(userAdminService.update(id, dto));
    }

    /** 重置密码 */
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody @Valid ResetPasswordDTO dto) {
        userAdminService.resetPassword(id, dto);
        return Result.ok();
    }

    /** 删除（软删）用户 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userAdminService.delete(id);
        return Result.ok();
    }
}
