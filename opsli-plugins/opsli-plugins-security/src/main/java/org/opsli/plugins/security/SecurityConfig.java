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
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opsli.plugins.security.exception.handler.AccessDeniedHandlerImpl;
import org.opsli.plugins.security.exception.handler.AuthenticationEntryPointImpl;
import org.opsli.plugins.security.filter.JwtFilterProvider;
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
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.Map;

/**
 * Spring Security 统一配置类
 * 所有安全相关配置都集中在此模块
 * 
 * 依赖注入说明：
 * - JwtFilterProvider 由上层模块（如 opsli-core）实现并提供
 * - 使用构造函数注入确保 Spring 正确管理依赖顺序
 *
 * @author Pace
 * @date 2019/6/19 下午11:55
 */
@Slf4j
@Configuration("pluginSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(AuthProperties.class)
@AllArgsConstructor
public class SecurityConfig {

    private final AuthProperties authProperties;
    private final AccessDeniedHandlerImpl accessDeniedHandler;
    private final AuthenticationEntryPointImpl authenticationEntryPoint;
    private final JwtFilterProvider jwtFilterProvider;

    /**
     * 配置安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Initializing SecurityFilterChain in opsli-plugins-security...");

        http
                .headers(headers -> headers
                        .httpStrictTransportSecurity(HeadersConfigurer.HstsConfig::disable)
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::disable)
                )
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .rememberMe(AbstractHttpConfigurer::disable);

        this.initAuthorizeRequests(http);

        log.info("SecurityFilterChain initialized successfully.");
        return http.build();
    }

    /**
     * 设置认证相关 URL 配置
     */
    private void initAuthorizeRequests(HttpSecurity http) throws Exception {
        List<String> permitAll = authProperties.getUrlExclusion() != null
                ? authProperties.getUrlExclusion().getPermitAll()
                : null;

        http.authorizeHttpRequests(authz -> {
            if (permitAll != null && !permitAll.isEmpty()) {
                String[] urlArray = permitAll.toArray(new String[0]);
                log.info("Configuring public URLs: {}", (Object) urlArray);
                authz.requestMatchers(urlArray).permitAll();
            }
            authz.anyRequest().authenticated();
        });

        if (jwtFilterProvider != null) {
            log.info("Adding JWT filter from provider: {}", jwtFilterProvider.getClass().getName());
            http.addFilterBefore(
                    jwtFilterProvider.createJwtFilter(),
                    jwtFilterProvider.getInsertBeforeFilter()
            );
        } else {
            log.warn("No JwtFilterProvider found. JWT authentication will not be enabled.");
        }

        http.exceptionHandling(exceptions -> exceptions
                .accessDeniedHandler(accessDeniedHandler)
                .authenticationEntryPoint(authenticationEntryPoint)
        );
    }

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
