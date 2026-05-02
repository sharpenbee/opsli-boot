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
package org.opsli.core.security.filter;

import lombok.AllArgsConstructor;
import org.opsli.core.security.service.UidUserDetailDetailServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT 认证过滤器工厂
 * 用于创建 JwtAuthenticationTokenFilter 实例
 *
 * @author Pace
 * @date 2026-05-02
 */
@Component
@AllArgsConstructor
public class JwtAuthenticationTokenFilterFactory {

    private final UidUserDetailDetailServiceImpl uidUserDetailDetailService;

    /**
     * 创建 JWT 认证过滤器
     * @return JwtAuthenticationTokenFilter 实例
     */
    public OncePerRequestFilter createFilter() {
        return new JwtAuthenticationTokenFilter(uidUserDetailDetailService);
    }
}
