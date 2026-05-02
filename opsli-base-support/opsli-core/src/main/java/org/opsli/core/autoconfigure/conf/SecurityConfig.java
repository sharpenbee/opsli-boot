/**
 * Copyright 2020 OPSLI 快速开发平台 https://www.opsli.com
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package org.opsli.core.autoconfigure.conf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * 核心模块安全辅助配置
 * 
 * 注意：主安全配置已迁移到 opsli-plugins-security 模块的 SecurityConfig
 * 此类保留用于向后兼容，不包含实际的安全配置
 *
 * @author Pace
 * @date  2025年05月31日17:02:33
 **/
@Slf4j
@Configuration("coreSecurityConfig")
public class SecurityConfig {

    /**
     * 主安全配置已迁移到 opsli-plugins-security 模块
     * 
     * 迁移内容包括：
     * - SecurityFilterChain 配置
     * - AuthenticationManager 配置
     * - @EnableWebSecurity 注解
     * - @EnableMethodSecurity 注解
     * 
     * 如需扩展安全配置，请：
     * 1. 实现 JwtAuthenticationFilterProvider 接口来自定义 JWT 过滤器
     * 2. 实现 AuthenticationProvider 接口来自定义认证逻辑
     */
    public SecurityConfig() {
        log.info("Core SecurityConfig loaded - Main security configuration is in opsli-plugins-security module");
    }
}
