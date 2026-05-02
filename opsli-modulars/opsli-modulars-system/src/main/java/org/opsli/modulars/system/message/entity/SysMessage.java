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
 * 个人消息表
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SysMessage extends BaseEntity {

    /**
     * 接收用户ID
     */
    private Long userId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 是否已读：0未读 1已读
     */
    private String isRead;

    /**
     * 阅读时间
     */
    private Date readTime;

    /**
     * 发送时间
     */
    private Date sendTime;

    /**
     * 消息类型：1系统消息 2通知消息
     */
    private String msgType;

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
