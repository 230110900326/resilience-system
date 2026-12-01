package com.resilience.vo;

import com.resilience.entity.SysUser;
import lombok.Data;

/** 登录/注册响应：token + 用户信息 */
@Data
public class LoginVO {
    private String token;
    private UserVO user;

    @Data
    public static class UserVO {
        private Long id;
        private String username;
        private String realName;
        private String role;
        private String email;
        private Integer status;

        public static UserVO from(SysUser u) {
            UserVO vo = new UserVO();
            vo.id = u.getId();
            vo.username = u.getUsername();
            vo.realName = u.getRealName();
            vo.role = u.getRole();
            vo.email = u.getEmail();
            vo.status = u.getStatus();
            return vo;
        }
    }
}
