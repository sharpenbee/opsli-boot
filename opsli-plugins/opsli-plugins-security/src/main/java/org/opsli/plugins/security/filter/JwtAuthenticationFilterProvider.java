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
package org.opsli.plugins.security.filter;

import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT 认证过滤器提供者接口
 * 用于解耦安全模块与具体业务实现
 *
 * @author Pace
 * @date 2026-05-02
 */
public interface JwtAuthenticationFilterProvider {

    /**
     * 创建 JWT 认证过滤器
     * @return OncePerRequestFilter 实例
     */
    OncePerRequestFilter createFilter();

    /**
     * 获取过滤器的优先级（在哪个过滤器之前）
     * @return 过滤器类
     */
    default Class<? extends jakarta.servlet.Filter> getBeforeFilter() {
        return org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class;
    }
}
