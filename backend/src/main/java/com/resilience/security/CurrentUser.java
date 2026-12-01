package com.resilience.security;

import com.resilience.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** 从 SecurityContext 获取当前登录用户的静态工具 */
public class CurrentUser {

    /** 获取当前登录用户，未登录抛出业务异常 */
    public static UserPrincipal get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        throw new BusinessException(401, "请先登录");
    }

    public static Long id() {
        return get().getId();
    }
}
