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

import org.opsli.api.wrapper.system.message.SysAnnouncementModel;
import org.opsli.core.base.service.interfaces.CrudServiceInterface;
import org.opsli.modulars.system.message.entity.SysAnnouncement;

import java.util.List;

/**
 * 系统公告 Service
 *
 * @author OPSLI
 * @date 2026-05-02
 */
public interface ISysAnnouncementService extends CrudServiceInterface<SysAnnouncement, SysAnnouncementModel> {

    /**
     * 发布公告
     * @param id 公告ID
     * @return 是否成功
     */
    boolean publish(String id);

    /**
     * 获取当前有效的公告列表（未过期且已发布）
     * @return 公告列表
     */
    List<SysAnnouncementModel> getValidAnnouncements();

}
