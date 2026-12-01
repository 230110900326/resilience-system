package com.resilience.tools;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 本地命令行工具：生成 BCrypt 密码哈希。
 *
 * 用途：seed.sql 里 admin 的密码字段是无效占位串（密码不进代码仓库）。
 * 首次部署时用本工具为 admin 生成真实哈希后 UPDATE 进库：
 *
 *   cd backend
 *   mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt
 *   java -cp "target/classes;$(cat target/cp.txt)" com.resilience.tools.BcryptTool '你的初始密码'
 *   mysql -u root -p resilience -e "UPDATE sys_user SET password='<上面输出的哈希>' WHERE username='admin'"
 *
 * 只做本地引导，生成后请立即登录并在「个人中心」修改密码。
 */
public final class BcryptTool {

    private BcryptTool() {
    }

    public static void main(String[] args) {
        if (args.length < 1 || args[0].isBlank()) {
            System.err.println("用法: java com.resilience.tools.BcryptTool <明文密码>");
            System.exit(1);
        }
        String hash = new BCryptPasswordEncoder().encode(args[0]);
        System.out.println(hash);
    }
}
