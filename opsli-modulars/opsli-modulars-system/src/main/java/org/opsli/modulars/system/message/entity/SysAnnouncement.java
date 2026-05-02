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
package org.opsli.modulars.system.message.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.opsli.core.base.entity.BaseEntity;

import java.util.Date;

/**
 * 系统公告表
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SysAnnouncement extends BaseEntity {

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 发布时间
     */
    private Date publishTime;

    /**
     * 过期时间
     */
    private Date expireTime;

    /**
     * 状态：0草稿 1已发布
     */
    private String status;

    /**
     * 发布人ID
     */
    private Long publishBy;

    /**
     * 多租户ID
     */
    private Long tenantId;

    // ========================================

    /**
     * 逻辑删除字段
     */
    @TableLogic
    private String deleted;

}
