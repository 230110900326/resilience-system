package com.resilience.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.entity.SysUser;
import com.resilience.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 管理员初始密码引导（仅显式配置时生效）。
 *
 * 背景：seed.sql 中 admin 的密码是无意义的 BCrypt 占位串（密码不进代码仓库），
 * 本地环境用 BcryptTool 生成哈希后手工 UPDATE；但 Render 等云平台没有进容器
 * 执行命令的入口，因此提供环境变量引导：
 *
 *   ADMIN_INITIAL_PASSWORD 设置后，启动时若 admin 仍是占位串，则写入其 BCrypt 哈希。
 *
 * 该变量只应作为云平台的环境变量配置，不写入任何文件；引导完成后即可从平台删掉该变量。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements CommandLineRunner {

    /** 与 db/seed.sql、db/h2/seed.sql 中的无效占位串保持一致 */
    static final String PLACEHOLDER_HASH = "$2a$10$NkQe3Yq7rVUcH5wX8mZn0OZf9dJk2LpQ4sTbWvCx6yAhMgNeRlTuO";

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String initial = System.getenv("ADMIN_INITIAL_PASSWORD");
        if (initial == null || initial.isBlank()) {
            return;
        }
        SysUser admin = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
        if (admin == null) {
            log.warn("ADMIN_INITIAL_PASSWORD 已配置但未找到 admin 账号，跳过引导");
            return;
        }
        if (!PLACEHOLDER_HASH.equals(admin.getPassword())) {
            log.info("admin 密码已完成引导，跳过");
            return;
        }
        if (initial.length() < 6) {
            log.warn("ADMIN_INITIAL_PASSWORD 长度不足 6 位，跳过引导");
            return;
        }
        admin.setPassword(passwordEncoder.encode(initial));
        sysUserMapper.updateById(admin);
        log.info("admin 初始密码引导完成，请尽快登录修改");
    }
}
