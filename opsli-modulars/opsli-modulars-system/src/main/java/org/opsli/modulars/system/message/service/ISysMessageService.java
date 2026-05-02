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
package org.opsli.modulars.system.message.service;

import org.opsli.api.wrapper.system.message.SysMessageModel;
import org.opsli.core.base.service.interfaces.CrudServiceInterface;
import org.opsli.modulars.system.message.entity.SysMessage;

import java.util.List;

/**
 * 个人消息 Service
 *
 * @author OPSLI
 * @date 2026-05-02
 */
public interface ISysMessageService extends CrudServiceInterface<SysMessage, SysMessageModel> {

    /**
     * 标记消息为已读
     * @param id 消息ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAsRead(String id, Long userId);

    /**
     * 获取用户未读消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     */
    int countUnread(Long userId);

    /**
     * 获取用户消息列表
     * @param userId 用户ID
     * @param isRead 是否已读（null表示查询全部）
     * @return 消息列表
     */
    List<SysMessageModel> getMessagesByUser(Long userId, String isRead);

}
