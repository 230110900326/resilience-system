package com.resilience.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/** 当前登录用户在 SecurityContext 中的载体 */
@Data
@AllArgsConstructor
public class UserPrincipal {
    private Long id;
    private String username;
    private String role;
}
