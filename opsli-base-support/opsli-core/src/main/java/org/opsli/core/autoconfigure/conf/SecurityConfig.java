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

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opsli.core.security.filter.JwtAuthenticationTokenFilter;
import org.opsli.core.security.service.UidUserDetailDetailServiceImpl;
import org.opsli.plugins.security.exception.handler.AccessDeniedHandlerImpl;
import org.opsli.plugins.security.exception.handler.AuthenticationEntryPointImpl;
import org.opsli.plugins.security.properties.AuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

/**
 * Security 过滤器链配置
 * 
 * 注意：
 * - @EnableWebSecurity 和 @EnableMethodSecurity 已在 opsli-plugins-security 模块中启用
 * - AuthenticationManager 已在 opsli-plugins-security 模块中配置
 * - 此类专注于 HttpSecurity 的具体配置
 *
 * @author Pace
 * @date  2025年05月31日17:02:33
 **/
@Slf4j
@AllArgsConstructor
@Configuration("coreSecurityConfig")
public class SecurityConfig {

    private final AuthProperties authProperties;
    private final AccessDeniedHandlerImpl accessDeniedHandler;
    private final AuthenticationEntryPointImpl authenticationEntryPoint;
    private final UidUserDetailDetailServiceImpl uidUserDetailDetailService;

    /**
     * 配置安全过滤器链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Initializing SecurityFilterChain...");
        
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

        http.addFilterBefore(
                new JwtAuthenticationTokenFilter(uidUserDetailDetailService),
                UsernamePasswordAuthenticationFilter.class
        );

        http.exceptionHandling(exceptions -> exceptions
                .accessDeniedHandler(accessDeniedHandler)
                .authenticationEntryPoint(authenticationEntryPoint)
        );
    }
}
