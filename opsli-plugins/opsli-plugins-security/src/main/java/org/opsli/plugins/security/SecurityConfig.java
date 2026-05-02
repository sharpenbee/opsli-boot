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
package org.opsli.plugins.security;

import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.opsli.plugins.security.properties.AuthProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;

/**
 * Spring Security 基础配置类
 * 提供安全相关的基础 Bean 定义
 * 
 * 注意：SecurityFilterChain 配置由依赖此模块的上层模块提供
 * 例如 opsli-core 模块中的配置类
 *
 * @author Pace
 * @date 2019/6/19 下午11:55
 */
@Slf4j
@Configuration("pluginSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    /**
     * 密码解析器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 主要的认证管理器 - 使用自定义的多Provider实现
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean
    public AuthenticationManager authenticationManager() {
        return new LazyAuthenticationManager();
    }

    /**
     * 延迟初始化的认证管理器，避免循环依赖
     */
    private static class LazyAuthenticationManager implements AuthenticationManager {

        private volatile AuthenticationManager delegate;

        @Override
        public org.springframework.security.core.Authentication authenticate(
                org.springframework.security.core.Authentication authentication)
                throws org.springframework.security.core.AuthenticationException {

            if (delegate == null) {
                synchronized (this) {
                    if (delegate == null) {
                        delegate = createAuthenticationManager();
                    }
                }
            }
            return delegate.authenticate(authentication);
        }

        private AuthenticationManager createAuthenticationManager() {
            Map<String, AuthenticationProvider> providerMap =
                    SpringUtil.getBeansOfType(AuthenticationProvider.class);

            List<AuthenticationProvider> authenticationProviderList =
                    Lists.newArrayListWithCapacity(providerMap.size());

            for (Map.Entry<String, AuthenticationProvider> providerEntry : providerMap.entrySet()) {
                authenticationProviderList.add(providerEntry.getValue());
            }

            if (authenticationProviderList.isEmpty()) {
                try {
                    AuthenticationConfiguration authConfig =
                            SpringUtil.getBean(AuthenticationConfiguration.class);
                    return authConfig.getAuthenticationManager();
                } catch (Exception e) {
                    throw new RuntimeException("Failed to create default AuthenticationManager", e);
                }
            }

            ProviderManager authenticationManager = new ProviderManager(authenticationProviderList);
            authenticationManager.setEraseCredentialsAfterAuthentication(false);
            return authenticationManager;
        }
    }
}
